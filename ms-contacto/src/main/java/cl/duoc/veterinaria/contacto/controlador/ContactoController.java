package cl.duoc.veterinaria.contacto.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.veterinaria.contacto.dto.ConversacionResponse;
import cl.duoc.veterinaria.contacto.dto.EstadoRequest;
import cl.duoc.veterinaria.contacto.dto.MensajeRequest;
import cl.duoc.veterinaria.contacto.dto.NoLeidosResponse;
import cl.duoc.veterinaria.contacto.dto.NuevaConversacionRequest;
import cl.duoc.veterinaria.contacto.seguridad.UsuarioAutenticado;
import cl.duoc.veterinaria.contacto.servicio.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contacto")
@Tag(name = "Contacto", description = "Conversaciones entre clientes y el personal de la tienda")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @PostMapping("/conversaciones")
    @Operation(summary = "Escribir a la tienda (formulario Contacto)",
            description = "Abierto a invitados. Si viene un token, la conversación queda asociada a esa cuenta.")
    public ResponseEntity<ConversacionResponse> crear(@Valid @RequestBody NuevaConversacionRequest datos,
                                                      @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactoService.crear(datos, usuario));
    }

    @GetMapping("/conversaciones")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Bandeja del personal", description = "Administrador y recepcionista. Filtros opcionales.")
    public List<ConversacionResponse> bandeja(
            @Parameter(description = "pendiente, respondida, cerrada o todas") @RequestParam(required = false) String estado,
            @Parameter(description = "Texto a buscar en asunto, nombre o correo") @RequestParam(required = false) String buscar) {
        return contactoService.bandeja(estado, buscar);
    }

    @GetMapping("/mis-conversaciones")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Conversaciones del cliente conectado")
    public List<ConversacionResponse> misConversaciones(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return contactoService.misConversaciones(usuario);
    }

    @GetMapping("/conversaciones/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Ver una conversación con todos sus mensajes", description = "403 si es de otra persona")
    public ConversacionResponse obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return contactoService.obtener(id, usuario);
    }

    @PostMapping("/conversaciones/{id}/mensajes")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Responder", description = "Si responde el personal queda \"respondida\"; si responde el cliente, \"pendiente\"")
    public ResponseEntity<ConversacionResponse> responder(@PathVariable Long id, @Valid @RequestBody MensajeRequest datos,
                                                          @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactoService.responder(id, datos.contenido(), usuario));
    }

    @PatchMapping("/conversaciones/{id}/leida")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Marcar como leída", description = "Deja en 0 los mensajes no leídos de quien la abre")
    public ResponseEntity<Void> marcarLeida(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        contactoService.marcarLeida(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/conversaciones/{id}/estado")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cerrar o reabrir", description = "Solo administrador o recepcionista. Estado: \"cerrada\" o \"abierta\"")
    public ConversacionResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest datos,
                                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return contactoService.cambiarEstado(id, datos.estado(), usuario);
    }

    @DeleteMapping("/conversaciones/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar una conversación", description = "Solo administrador")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        contactoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/no-leidos")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cantidad de mensajes no leídos (para el aviso del menú)")
    public NoLeidosResponse noLeidos(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return contactoService.noLeidos(usuario);
    }
}
