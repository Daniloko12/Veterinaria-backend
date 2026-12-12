package cl.duoc.veterinaria.contacto.modelo;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Tabla "mensajes": cada mensaje de una conversación */
@Entity
@Table(name = "mensajes")
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conversacion_id")
    private Conversacion conversacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AutorMensaje autor;

    @Column(nullable = false, length = 100)
    private String autorNombre;

    /** Id del usuario en ms-usuarios (null si escribió como invitado) */
    private Long autorId;

    @Column(nullable = false, length = 2000)
    private String contenido;

    @Column(nullable = false)
    private Instant enviadoEn;

    protected Mensaje() {
    }

    public Mensaje(AutorMensaje autor, String autorNombre, Long autorId, String contenido) {
        this.autor = autor;
        this.autorNombre = autorNombre;
        this.autorId = autorId;
        this.contenido = contenido;
        this.enviadoEn = Instant.now();
    }

    void setConversacion(Conversacion conversacion) { this.conversacion = conversacion; }

    public Long getId() { return id; }
    public Conversacion getConversacion() { return conversacion; }
    public AutorMensaje getAutor() { return autor; }
    public String getAutorNombre() { return autorNombre; }
    public Long getAutorId() { return autorId; }
    public String getContenido() { return contenido; }
    public Instant getEnviadoEn() { return enviadoEn; }
}
