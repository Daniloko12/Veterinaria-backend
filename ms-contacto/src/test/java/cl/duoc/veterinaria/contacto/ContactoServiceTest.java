package cl.duoc.veterinaria.contacto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import cl.duoc.veterinaria.contacto.dto.ConversacionResponse;
import cl.duoc.veterinaria.contacto.dto.NuevaConversacionRequest;
import cl.duoc.veterinaria.contacto.excepcion.AccesoDenegadoException;
import cl.duoc.veterinaria.contacto.modelo.AutorMensaje;
import cl.duoc.veterinaria.contacto.modelo.Conversacion;
import cl.duoc.veterinaria.contacto.modelo.EstadoConversacion;
import cl.duoc.veterinaria.contacto.modelo.Mensaje;
import cl.duoc.veterinaria.contacto.repositorio.ConversacionRepository;
import cl.duoc.veterinaria.contacto.seguridad.UsuarioAutenticado;
import cl.duoc.veterinaria.contacto.servicio.ContactoService;

/**
 * Pruebas de las reglas del contacto. La base de datos se reemplaza por un mock de Mockito.
 */
class ContactoServiceTest {

    private static final UsuarioAutenticado CLIENTE = new UsuarioAutenticado(3L, "cliente@correo.cl", "CLIENTE", "Cliente");
    private static final UsuarioAutenticado OTRO_CLIENTE = new UsuarioAutenticado(9L, "otro@correo.cl", "CLIENTE", "Otro");
    private static final UsuarioAutenticado RECEPCION = new UsuarioAutenticado(2L, "recepcion@veterinaria.cl", "RECEPCIONISTA", "Recepción");

    private final ConversacionRepository conversaciones = mock(ConversacionRepository.class);
    private final ContactoService servicio = new ContactoService(conversaciones);

    @BeforeEach
    void configurar() {
        // Al guardar, la "base de datos" le pone el id 7 a la conversación
        when(conversaciones.save(any(Conversacion.class))).thenAnswer(invocacion -> {
            Conversacion conversacion = invocacion.getArgument(0);
            ReflectionTestUtils.setField(conversacion, "id", 7L);
            return conversacion;
        });
    }

    private Conversacion conversacionDelCliente() {
        Conversacion conversacion = new Conversacion("Consulta", 3L, "Cliente Demo", "cliente@correo.cl");
        conversacion.agregarMensaje(new Mensaje(AutorMensaje.CLIENTE, "Cliente Demo", 3L, "Hola"));
        ReflectionTestUtils.setField(conversacion, "id", 7L);
        return conversacion;
    }

    @Test
    void unInvitadoPuedeEscribirYLaConversacionQuedaPendiente() {
        ConversacionResponse creada = servicio.crear(
                new NuevaConversacionRequest("Ana Rojas", "Ana.Rojas@Correo.cl", "Despacho", "¿Llegan a Machalí?"), null);

        assertEquals("pendiente", creada.estado());
        assertEquals("CON-00007", creada.numero());
        assertEquals("ana.rojas@correo.cl", creada.clienteCorreo());
        assertFalse(creada.clienteRegistrado());
        assertEquals(1, creada.mensajes().size());
    }

    @Test
    void cuandoRespondeElPersonalQuedaRespondidaYElClienteTieneUnNoLeido() {
        Conversacion conversacion = conversacionDelCliente();
        when(conversaciones.findById(7L)).thenReturn(Optional.of(conversacion));

        ConversacionResponse respuesta = servicio.responder(7L, "¡Hola! Sí, despachamos.", RECEPCION);

        assertEquals("respondida", respuesta.estado());
        assertEquals(1, conversacion.getNoLeidosCliente());
        assertEquals(0, conversacion.getNoLeidosPersonal());
        assertEquals("personal", respuesta.mensajes().get(1).autor());
    }

    @Test
    void unClienteNoPuedeVerLaConversacionDeOtro() {
        when(conversaciones.findById(7L)).thenReturn(Optional.of(conversacionDelCliente()));

        assertThrows(AccesoDenegadoException.class, () -> servicio.obtener(7L, OTRO_CLIENTE));
    }

    @Test
    void elClienteVeLoQueEscribioComoInvitadoConSuCorreo() {
        Conversacion deInvitado = new Conversacion("Consulta", null, "Cliente Demo", "cliente@correo.cl");
        deInvitado.agregarMensaje(new Mensaje(AutorMensaje.CLIENTE, "Cliente Demo", null, "Hola"));
        when(conversaciones.findById(7L)).thenReturn(Optional.of(deInvitado));

        ConversacionResponse vista = servicio.obtener(7L, CLIENTE);

        assertEquals("Consulta", vista.asunto());
        assertTrue(deInvitado.getUsuarioId() != null);
    }

    @Test
    void siElClienteVuelveAEscribirEnUnaCerradaSeReabre() {
        Conversacion conversacion = conversacionDelCliente();
        conversacion.setEstado(EstadoConversacion.CERRADA);
        when(conversaciones.findById(7L)).thenReturn(Optional.of(conversacion));

        ConversacionResponse respuesta = servicio.responder(7L, "Tengo otra duda", CLIENTE);

        assertEquals("pendiente", respuesta.estado());
    }
}
