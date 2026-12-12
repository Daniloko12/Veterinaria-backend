package cl.duoc.veterinaria.contacto.servicio;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.veterinaria.contacto.dto.ConversacionResponse;
import cl.duoc.veterinaria.contacto.dto.NoLeidosResponse;
import cl.duoc.veterinaria.contacto.dto.NuevaConversacionRequest;
import cl.duoc.veterinaria.contacto.excepcion.AccesoDenegadoException;
import cl.duoc.veterinaria.contacto.excepcion.RecursoNoEncontradoException;
import cl.duoc.veterinaria.contacto.excepcion.SolicitudInvalidaException;
import cl.duoc.veterinaria.contacto.modelo.AutorMensaje;
import cl.duoc.veterinaria.contacto.modelo.Conversacion;
import cl.duoc.veterinaria.contacto.modelo.EstadoConversacion;
import cl.duoc.veterinaria.contacto.modelo.Mensaje;
import cl.duoc.veterinaria.contacto.repositorio.ConversacionRepository;
import cl.duoc.veterinaria.contacto.seguridad.UsuarioAutenticado;

/**
 * Reglas del contacto:
 * - Cualquiera puede escribir desde la página Contacto (con o sin cuenta).
 * - El cliente ve sus conversaciones: las de su cuenta y las que escribió como invitado con su correo
 *   (al verlas por primera vez quedan asociadas a su cuenta).
 * - El personal (administrador y recepcionista) ve todas, responde y puede cerrarlas.
 * - Cada lado lleva su contador de mensajes no leídos.
 */
@Service
public class ContactoService {

    private final ConversacionRepository conversaciones;

    public ContactoService(ConversacionRepository conversaciones) {
        this.conversaciones = conversaciones;
    }

    /** Nueva conversación desde la página Contacto. Si hay sesión, queda asociada a la cuenta */
    @Transactional
    public ConversacionResponse crear(NuevaConversacionRequest datos, UsuarioAutenticado usuario) {
        boolean conCuenta = usuario != null && usuario.id() != null;
        String correo = conCuenta ? usuario.correo() : datos.correo().trim().toLowerCase(Locale.ROOT);
        Conversacion conversacion = new Conversacion(datos.asunto().trim(), conCuenta ? usuario.id() : null,
                datos.nombre().trim(), correo);
        conversacion.agregarMensaje(new Mensaje(AutorMensaje.CLIENTE, datos.nombre().trim(),
                conCuenta ? usuario.id() : null, datos.mensaje().trim()));
        return ConversacionResponse.detalle(conversaciones.save(conversacion), false);
    }

    /** Conversaciones del cliente conectado, la más reciente primero */
    @Transactional
    public List<ConversacionResponse> misConversaciones(UsuarioAutenticado usuario) {
        List<Conversacion> lista = conversaciones.buscarDelCliente(usuario.id(), usuario.correo());
        lista.stream().filter(c -> c.getUsuarioId() == null).forEach(c -> c.setUsuarioId(usuario.id()));
        return lista.stream().map(c -> ConversacionResponse.resumen(c, false)).toList();
    }

    /** Bandeja del personal con filtro por estado ("pendiente", "respondida", "cerrada") y texto */
    @Transactional(readOnly = true)
    public List<ConversacionResponse> bandeja(String estado, String buscar) {
        EstadoConversacion filtro = leerEstadoFiltro(estado);
        String texto = normalizar(buscar);
        return conversaciones.findAllByOrderByActualizadaEnDesc().stream()
                .filter(c -> filtro == null || c.getEstado() == filtro)
                .filter(c -> texto.isEmpty()
                        || normalizar(c.getAsunto()).contains(texto)
                        || normalizar(c.getClienteNombre()).contains(texto)
                        || normalizar(c.getClienteCorreo()).contains(texto))
                .map(c -> ConversacionResponse.resumen(c, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConversacionResponse obtener(Long id, UsuarioAutenticado usuario) {
        Conversacion conversacion = buscarConAcceso(id, usuario);
        return ConversacionResponse.detalle(conversacion, usuario.esPersonal());
    }

    /** Agrega una respuesta. El autor (cliente o personal) sale del token */
    @Transactional
    public ConversacionResponse responder(Long id, String contenido, UsuarioAutenticado usuario) {
        Conversacion conversacion = buscarConAcceso(id, usuario);
        boolean personal = usuario.esPersonal() && !esDueno(conversacion, usuario);
        String nombre = usuario.nombre() == null || usuario.nombre().isBlank() ? usuario.correo() : usuario.nombre();
        conversacion.agregarMensaje(new Mensaje(personal ? AutorMensaje.PERSONAL : AutorMensaje.CLIENTE,
                personal ? nombre : conversacion.getClienteNombre(), usuario.id(), contenido.trim()));
        // Quien escribe ya leyó todo lo anterior
        if (personal) {
            conversacion.setNoLeidosPersonal(0);
        } else {
            conversacion.setNoLeidosCliente(0);
        }
        return ConversacionResponse.detalle(conversaciones.save(conversacion), personal);
    }

    /** Deja en 0 los no leídos de quien abre la conversación */
    @Transactional
    public void marcarLeida(Long id, UsuarioAutenticado usuario) {
        Conversacion conversacion = buscarConAcceso(id, usuario);
        if (usuario.esPersonal() && !esDueno(conversacion, usuario)) {
            conversacion.setNoLeidosPersonal(0);
        } else {
            conversacion.setNoLeidosCliente(0);
        }
    }

    /** "cerrada" da el caso por resuelto; "abierta" lo reabre */
    @Transactional
    public ConversacionResponse cambiarEstado(Long id, String estado, UsuarioAutenticado usuario) {
        Conversacion conversacion = buscarConAcceso(id, usuario);
        String texto = estado == null ? "" : estado.trim().toLowerCase(Locale.ROOT);
        switch (texto) {
            case "cerrada" -> conversacion.setEstado(EstadoConversacion.CERRADA);
            case "abierta" -> conversacion.reabrir();
            default -> throw new SolicitudInvalidaException("estado", "El estado debe ser \"cerrada\" o \"abierta\"");
        }
        return ConversacionResponse.detalle(conversacion, usuario.esPersonal() && !esDueno(conversacion, usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        conversaciones.delete(buscar(id));
    }

    @Transactional(readOnly = true)
    public NoLeidosResponse noLeidos(UsuarioAutenticado usuario) {
        if (usuario.esPersonal()) {
            return new NoLeidosResponse(conversaciones.countByNoLeidosPersonalGreaterThan(0),
                    conversaciones.countByEstado(EstadoConversacion.PENDIENTE));
        }
        List<Conversacion> lista = conversaciones.buscarDelCliente(usuario.id(), usuario.correo());
        long noLeidos = lista.stream().mapToLong(Conversacion::getNoLeidosCliente).sum();
        long pendientes = lista.stream().filter(c -> c.getEstado() == EstadoConversacion.PENDIENTE).count();
        return new NoLeidosResponse(noLeidos, pendientes);
    }

    private Conversacion buscar(Long id) {
        return conversaciones.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la conversación " + id));
    }

    /** El personal ve todas; el cliente solo las suyas (403 si es de otra persona) */
    private Conversacion buscarConAcceso(Long id, UsuarioAutenticado usuario) {
        Conversacion conversacion = buscar(id);
        if (usuario.esPersonal() || esDueno(conversacion, usuario)) {
            if (conversacion.getUsuarioId() == null && esDueno(conversacion, usuario)) {
                conversacion.setUsuarioId(usuario.id());
            }
            return conversacion;
        }
        throw new AccesoDenegadoException("Esta conversación pertenece a otra persona");
    }

    private static boolean esDueno(Conversacion conversacion, UsuarioAutenticado usuario) {
        if (conversacion.getUsuarioId() != null) {
            return conversacion.getUsuarioId().equals(usuario.id());
        }
        return usuario.correo() != null && usuario.correo().equalsIgnoreCase(conversacion.getClienteCorreo());
    }

    private static EstadoConversacion leerEstadoFiltro(String estado) {
        if (estado == null || estado.isBlank() || estado.equalsIgnoreCase("todas")) {
            return null;
        }
        for (EstadoConversacion valor : EstadoConversacion.values()) {
            if (valor.name().equalsIgnoreCase(estado.trim())) {
                return valor;
            }
        }
        throw new SolicitudInvalidaException("estado", "Filtro inválido: use pendiente, respondida, cerrada o todas");
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).trim();
    }
}
