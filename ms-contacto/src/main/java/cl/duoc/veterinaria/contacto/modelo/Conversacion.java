package cl.duoc.veterinaria.contacto.modelo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Tabla "conversaciones": un caso de contacto entre un cliente y el personal.
 * Lleva la cuenta de los mensajes no leídos de cada lado para mostrar avisos.
 */
@Entity
@Table(name = "conversaciones")
public class Conversacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String asunto;

    /** Id del cliente en ms-usuarios; null si escribió sin iniciar sesión */
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String clienteNombre;

    @Column(nullable = false, length = 100)
    private String clienteCorreo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoConversacion estado;

    /** Mensajes del personal que el cliente todavía no lee */
    @Column(nullable = false)
    private int noLeidosCliente;

    /** Mensajes del cliente que el personal todavía no lee */
    @Column(nullable = false)
    private int noLeidosPersonal;

    @Column(nullable = false, updatable = false)
    private Instant creadaEn;

    @Column(nullable = false)
    private Instant actualizadaEn;

    @OneToMany(mappedBy = "conversacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("enviadoEn ASC, id ASC")
    private List<Mensaje> mensajes = new ArrayList<>();

    protected Conversacion() {
    }

    public Conversacion(String asunto, Long usuarioId, String clienteNombre, String clienteCorreo) {
        this.asunto = asunto;
        this.usuarioId = usuarioId;
        this.clienteNombre = clienteNombre;
        this.clienteCorreo = clienteCorreo;
        this.estado = EstadoConversacion.PENDIENTE;
        this.creadaEn = Instant.now();
        this.actualizadaEn = this.creadaEn;
    }

    /**
     * Agrega un mensaje y actualiza el estado:
     * si escribe el cliente queda PENDIENTE (y el personal tiene un no leído más);
     * si escribe el personal queda RESPONDIDA (y el cliente tiene un no leído más).
     * Si estaba CERRADA, se reabre.
     */
    public void agregarMensaje(Mensaje mensaje) {
        mensaje.setConversacion(this);
        mensajes.add(mensaje);
        actualizadaEn = mensaje.getEnviadoEn();
        if (mensaje.getAutor() == AutorMensaje.CLIENTE) {
            estado = EstadoConversacion.PENDIENTE;
            noLeidosPersonal++;
        } else {
            estado = EstadoConversacion.RESPONDIDA;
            noLeidosCliente++;
        }
    }

    /** Al reabrir, el estado depende de quién escribió el último mensaje */
    public void reabrir() {
        Mensaje ultimo = getUltimoMensaje();
        estado = ultimo != null && ultimo.getAutor() == AutorMensaje.PERSONAL
                ? EstadoConversacion.RESPONDIDA : EstadoConversacion.PENDIENTE;
    }

    public Mensaje getUltimoMensaje() {
        return mensajes.isEmpty() ? null : mensajes.get(mensajes.size() - 1);
    }

    public Long getId() { return id; }
    public String getAsunto() { return asunto; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getClienteNombre() { return clienteNombre; }
    public String getClienteCorreo() { return clienteCorreo; }
    public EstadoConversacion getEstado() { return estado; }
    public void setEstado(EstadoConversacion estado) { this.estado = estado; }
    public int getNoLeidosCliente() { return noLeidosCliente; }
    public void setNoLeidosCliente(int noLeidosCliente) { this.noLeidosCliente = noLeidosCliente; }
    public int getNoLeidosPersonal() { return noLeidosPersonal; }
    public void setNoLeidosPersonal(int noLeidosPersonal) { this.noLeidosPersonal = noLeidosPersonal; }
    public Instant getCreadaEn() { return creadaEn; }
    public Instant getActualizadaEn() { return actualizadaEn; }
    public List<Mensaje> getMensajes() { return mensajes; }
}
