package cl.duoc.veterinaria.imagenes.controlador;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import cl.duoc.veterinaria.imagenes.dto.ImagenResponse;
import cl.duoc.veterinaria.imagenes.modelo.Imagen;
import cl.duoc.veterinaria.imagenes.servicio.ImagenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/imagenes")
@Tag(name = "Imágenes", description = "Fotos de productos, categorías y artículos. Ver es público; subir y eliminar, solo administrador.")
public class ImagenController {

    private final ImagenService imagenService;

    public ImagenController(ImagenService imagenService) {
        this.imagenService = imagenService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Subir una imagen",
            description = "JPG, PNG, WEBP, AVIF o GIF de hasta 5 MB. Responde 201 con la url para usar en el campo imagen.")
    public ResponseEntity<ImagenResponse> subir(@RequestPart("archivo") MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(imagenService.subir(archivo));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar imágenes (galería del panel)", description = "Administrador y recepcionista")
    public List<ImagenResponse> listar() {
        return imagenService.listar();
    }

    /**
     * Entrega la foto. Como cada imagen tiene un nombre único que nunca cambia,
     * el navegador puede guardarla en caché por un año sin riesgo de mostrar una versión antigua.
     */
    @GetMapping("/{nombre}")
    @Operation(summary = "Ver una imagen", description = "Público. Es la URL que usa la tienda en las etiquetas <img>.")
    public ResponseEntity<byte[]> ver(@PathVariable String nombre) {
        Imagen imagen = imagenService.obtener(nombre);
        ResponseEntity.BodyBuilder respuesta = ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(imagen.getTipo()))
                .cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable())
                .eTag("\"" + imagen.getNombre() + "\"")
                .header("X-Content-Type-Options", "nosniff");
        if (imagen.getTipo().contains("svg")) {
            // Las ilustraciones SVG iniciales no pueden ejecutar código aunque se abran directamente
            respuesta.header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'");
        }
        return respuesta.header(HttpHeaders.CONTENT_DISPOSITION, "inline").body(imagen.getDatos());
    }

    @GetMapping("/{nombre}/info")
    @Operation(summary = "Datos de una imagen", description = "Público. 404 si no existe (lo usan ms-productos y ms-blog para validar).")
    public ImagenResponse info(@PathVariable String nombre) {
        return imagenService.info(nombre);
    }

    @DeleteMapping("/{nombre}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar una imagen", description = "Solo administrador")
    public ResponseEntity<Void> eliminar(@PathVariable String nombre) {
        imagenService.eliminar(nombre);
        return ResponseEntity.noContent().build();
    }
}
