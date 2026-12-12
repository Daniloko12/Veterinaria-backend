package cl.duoc.veterinaria.carrito.modelo;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tabla "items_carrito": un producto dentro del carrito de un usuario.
 * Guarda una copia del nombre, el precio y la imagen del último momento en que se consultó
 * ms-productos: si ese servicio se cae, el carrito igual se puede mostrar.
 */
@Entity
@Table(name = "items_carrito")
public class ItemCarrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id del usuario en ms-usuarios */
    @Column(nullable = false)
    private Long usuarioId;

    /** Id del producto en ms-productos (otra base de datos, por eso no es una relación JPA) */
    @Column(nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, length = 100)
    private String nombre;

    /** Precio unitario final (con descuento) de la última consulta */
    @Column(nullable = false)
    private Integer precio;

    @Column(length = 500)
    private String imagen;

    @Column(nullable = false, updatable = false)
    private Instant agregadoEn;

    @Column(nullable = false)
    private Instant actualizadoEn;

    protected ItemCarrito() {
    }

    public ItemCarrito(Long usuarioId, Long productoId, Integer cantidad) {
        this.usuarioId = usuarioId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.agregadoEn = Instant.now();
        this.actualizadoEn = this.agregadoEn;
    }

    /** Actualiza la copia de los datos del producto */
    public void copiarDatos(String nombre, Integer precio, String imagen) {
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = imagen;
        this.actualizadoEn = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getProductoId() { return productoId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; this.actualizadoEn = Instant.now(); }
    public String getNombre() { return nombre; }
    public Integer getPrecio() { return precio; }
    public String getImagen() { return imagen; }
    public Instant getAgregadoEn() { return agregadoEn; }
    public Instant getActualizadoEn() { return actualizadoEn; }
}
