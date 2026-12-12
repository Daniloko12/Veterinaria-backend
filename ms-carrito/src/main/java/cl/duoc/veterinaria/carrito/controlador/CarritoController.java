package cl.duoc.veterinaria.carrito.controlador;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.veterinaria.carrito.dto.AgregarItemRequest;
import cl.duoc.veterinaria.carrito.dto.CantidadRequest;
import cl.duoc.veterinaria.carrito.dto.CarritoResponse;
import cl.duoc.veterinaria.carrito.dto.FusionarRequest;
import cl.duoc.veterinaria.carrito.seguridad.UsuarioAutenticado;
import cl.duoc.veterinaria.carrito.servicio.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/carrito")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Carrito", description = "Carrito del usuario conectado (requiere token)")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    @Operation(summary = "Ver mi carrito", description = "Con precios y stock consultados en el momento a ms-productos")
    public CarritoResponse obtener(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return carritoService.obtener(usuario.id());
    }

    @PostMapping("/items")
    @Operation(summary = "Agregar un producto", description = "Si ya estaba, suma la cantidad. 409 si no hay stock suficiente.")
    public CarritoResponse agregar(@Valid @RequestBody AgregarItemRequest datos,
                                   @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return carritoService.agregar(usuario.id(), datos.productoId(), datos.cantidad());
    }

    @PutMapping("/items/{productoId}")
    @Operation(summary = "Cambiar la cantidad", description = "0 quita el producto. 409 si no hay stock suficiente.")
    public CarritoResponse cambiarCantidad(@PathVariable Long productoId, @Valid @RequestBody CantidadRequest datos,
                                           @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return carritoService.cambiarCantidad(usuario.id(), productoId, datos.cantidad());
    }

    @DeleteMapping("/items/{productoId}")
    @Operation(summary = "Quitar un producto")
    public CarritoResponse quitar(@PathVariable Long productoId, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return carritoService.quitar(usuario.id(), productoId);
    }

    @DeleteMapping
    @Operation(summary = "Vaciar el carrito", description = "Lo usa la tienda después de una compra pagada")
    public ResponseEntity<Void> vaciar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        carritoService.vaciar(usuario.id());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/fusionar")
    @Operation(summary = "Juntar el carrito del navegador con el guardado",
            description = "Al iniciar sesión, la tienda envía lo que el usuario agregó antes de conectarse")
    public CarritoResponse fusionar(@Valid @RequestBody FusionarRequest datos,
                                    @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return carritoService.fusionar(usuario.id(), datos.items());
    }
}
