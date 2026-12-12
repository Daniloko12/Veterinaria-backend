package cl.duoc.veterinaria.carrito.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Carrito que el usuario armó antes de iniciar sesión (guardado en su navegador) */
public record FusionarRequest(@NotNull(message = "Faltan los productos") List<@Valid AgregarItemRequest> items) {
}
