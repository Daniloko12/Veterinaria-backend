package cl.duoc.veterinaria.blog.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.veterinaria.blog.dto.ArticuloRequest;
import cl.duoc.veterinaria.blog.dto.ArticuloResponse;
import cl.duoc.veterinaria.blog.excepcion.AccesoDenegadoException;
import cl.duoc.veterinaria.blog.seguridad.UsuarioAutenticado;
import cl.duoc.veterinaria.blog.servicio.ArticuloService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/blog/articulos")
@Tag(name = "Blog", description = "Artículos del blog. Lectura pública; escritura solo administrador.")
public class ArticuloController {

    private final ArticuloService articuloService;

    public ArticuloController(ArticuloService articuloService) {
        this.articuloService = articuloService;
    }

    @GetMapping
    @Operation(summary = "Listar artículos", description = "Publicados, del más nuevo al más antiguo. "
            + "Con borradores=true (solo administrador) incluye los borradores.")
    public List<ArticuloResponse> listar(
            @Parameter(description = "true = incluir borradores (requiere token de administrador)")
            @RequestParam(required = false, defaultValue = "false") boolean borradores,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        if (borradores && !esAdministrador(usuario)) {
            throw new AccesoDenegadoException("Solo el administrador puede ver los borradores");
        }
        return articuloService.listar(borradores);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un artículo")
    public ArticuloResponse obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return articuloService.obtener(id, esAdministrador(usuario));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear artículo", description = "400 si la imagen no existe en ms-imagenes")
    public ResponseEntity<ArticuloResponse> crear(@Valid @RequestBody ArticuloRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articuloService.crear(datos));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar artículo", description = "También sirve para publicar u ocultar (campo publicado)")
    public ArticuloResponse actualizar(@PathVariable Long id, @Valid @RequestBody ArticuloRequest datos) {
        return articuloService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar artículo")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        articuloService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private static boolean esAdministrador(UsuarioAutenticado usuario) {
        return usuario != null && "ADMINISTRADOR".equals(usuario.rol());
    }
}
