package cl.duoc.veterinaria.blog.modelo;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla "articulos": cada publicación del blog. Los párrafos se separan con una línea en blanco */
@Entity
@Table(name = "articulos")
public class Articulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 300)
    private String resumen;

    @Column(nullable = false, length = 10000)
    private String contenido;

    @Column(nullable = false, length = 500)
    private String imagen;

    @Column(nullable = false, length = 100)
    private String autor;

    /** false = borrador: solo lo ve el administrador */
    @Column(nullable = false)
    private boolean publicado;

    @Column(nullable = false)
    private Instant fechaPublicacion;

    @Column(nullable = false)
    private Instant actualizadoEn;

    public Articulo() {
        this.fechaPublicacion = Instant.now();
        this.actualizadoEn = this.fechaPublicacion;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getResumen() { return resumen; }
    public void setResumen(String resumen) { this.resumen = resumen; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public boolean isPublicado() { return publicado; }
    public void setPublicado(boolean publicado) { this.publicado = publicado; }
    public Instant getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(Instant fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public Instant getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(Instant actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
