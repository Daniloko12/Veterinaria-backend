package cl.duoc.veterinaria.imagenes.modelo;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/**
 * Tabla "imagenes": la foto se guarda en la base de datos (columna LONGBLOB).
 * Los demás microservicios solo guardan su URL: /api/imagenes/{nombre}.
 */
@Entity
@Table(name = "imagenes")
public class Imagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre público y único, por ejemplo 3f9c2a7e1b.jpg */
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    /** Nombre del archivo en el computador de quien la subió */
    @Column(length = 255)
    private String nombreOriginal;

    /** Tipo MIME: image/jpeg, image/png, image/webp, image/gif o image/svg+xml */
    @Column(nullable = false, length = 50)
    private String tipo;

    /** Tamaño en bytes */
    @Column(nullable = false)
    private Long tamano;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] datos;

    @Column(nullable = false, updatable = false)
    private Instant creadaEn;

    protected Imagen() {
    }

    public Imagen(String nombre, String nombreOriginal, String tipo, byte[] datos) {
        this.nombre = nombre;
        this.nombreOriginal = nombreOriginal;
        this.tipo = tipo;
        this.datos = datos;
        this.tamano = (long) datos.length;
        this.creadaEn = Instant.now();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNombreOriginal() { return nombreOriginal; }
    public String getTipo() { return tipo; }
    public Long getTamano() { return tamano; }
    public byte[] getDatos() { return datos; }
    public Instant getCreadaEn() { return creadaEn; }
}
