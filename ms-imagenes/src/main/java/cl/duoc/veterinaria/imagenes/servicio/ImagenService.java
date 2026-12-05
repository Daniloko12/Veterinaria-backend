package cl.duoc.veterinaria.imagenes.servicio;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import cl.duoc.veterinaria.imagenes.dto.ImagenResponse;
import cl.duoc.veterinaria.imagenes.excepcion.RecursoNoEncontradoException;
import cl.duoc.veterinaria.imagenes.excepcion.SolicitudInvalidaException;
import cl.duoc.veterinaria.imagenes.modelo.Imagen;
import cl.duoc.veterinaria.imagenes.repositorio.ImagenRepository;

/**
 * Reglas de las imágenes:
 * - Solo se aceptan JPG, PNG, WEBP, AVIF o GIF de hasta 5 MB (se revisa el contenido real del archivo).
 * - Cada imagen recibe un nombre único al azar, así una foto nueva nunca reemplaza a otra
 *   y el navegador siempre muestra la versión correcta.
 */
@Service
public class ImagenService {

    public static final long TAMANO_MAXIMO = 5L * 1024 * 1024;

    private final ImagenRepository imagenes;

    public ImagenService(ImagenRepository imagenes) {
        this.imagenes = imagenes;
    }

    @Transactional
    public ImagenResponse subir(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new SolicitudInvalidaException("archivo", "Selecciona una imagen");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new SolicitudInvalidaException("archivo", "La imagen no puede superar 5 MB");
        }
        byte[] datos;
        try {
            datos = archivo.getBytes();
        } catch (IOException e) {
            throw new SolicitudInvalidaException("archivo", "No se pudo leer el archivo");
        }
        TipoImagen tipo = TipoImagen.detectar(datos);
        if (tipo == null) {
            throw new SolicitudInvalidaException("archivo", "El archivo debe ser una imagen JPG, PNG, WEBP, AVIF o GIF");
        }
        String nombre = UUID.randomUUID().toString().replace("-", "") + "." + tipo.extension();
        Imagen imagen = imagenes.save(new Imagen(nombre, limpiarNombre(archivo.getOriginalFilename()), tipo.mime(), datos));
        return new ImagenResponse(imagen.getNombre(), imagen.getNombreOriginal(), imagen.getTipo(), imagen.getTamano(),
                imagen.getCreadaEn());
    }

    @Transactional(readOnly = true)
    public List<ImagenResponse> listar() {
        return imagenes.listarSinDatos();
    }

    @Transactional(readOnly = true)
    public ImagenResponse info(String nombre) {
        return imagenes.buscarInfo(nombre)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la imagen " + nombre));
    }

    @Transactional(readOnly = true)
    public Imagen obtener(String nombre) {
        return imagenes.findByNombre(nombre)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la imagen " + nombre));
    }

    @Transactional
    public void eliminar(String nombre) {
        imagenes.delete(obtener(nombre));
    }

    private static String limpiarNombre(String nombre) {
        if (nombre == null) {
            return "";
        }
        String limpio = nombre.replace("\\", "/");
        limpio = limpio.substring(limpio.lastIndexOf('/') + 1).trim();
        return limpio.length() > 255 ? limpio.substring(limpio.length() - 255) : limpio;
    }
}
