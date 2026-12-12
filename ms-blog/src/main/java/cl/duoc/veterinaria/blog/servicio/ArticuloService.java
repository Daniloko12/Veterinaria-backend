package cl.duoc.veterinaria.blog.servicio;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.veterinaria.blog.dto.ArticuloRequest;
import cl.duoc.veterinaria.blog.dto.ArticuloResponse;
import cl.duoc.veterinaria.blog.excepcion.RecursoNoEncontradoException;
import cl.duoc.veterinaria.blog.modelo.Articulo;
import cl.duoc.veterinaria.blog.repositorio.ArticuloRepository;

/**
 * Reglas del blog:
 * - La tienda solo muestra los artículos publicados, del más nuevo al más antiguo.
 * - Un borrador (publicado = false) solo lo ve el administrador.
 * - La imagen debe existir en ms-imagenes.
 * - Al publicar un borrador, la fecha de publicación pasa a ser la de ese momento.
 */
@Service
public class ArticuloService {

    public static final String AUTOR_POR_DEFECTO = "Equipo Veterinaria San Marcos";

    private final ArticuloRepository articulos;
    private final ImagenesClient imagenes;

    public ArticuloService(ArticuloRepository articulos, ImagenesClient imagenes) {
        this.articulos = articulos;
        this.imagenes = imagenes;
    }

    @Transactional(readOnly = true)
    public List<ArticuloResponse> listar(boolean incluirBorradores) {
        List<Articulo> lista = incluirBorradores
                ? articulos.findAllByOrderByFechaPublicacionDesc()
                : articulos.findByPublicadoTrueOrderByFechaPublicacionDesc();
        return lista.stream().map(ArticuloResponse::desde).toList();
    }

    /** Un borrador responde 404 a quien no es administrador */
    @Transactional(readOnly = true)
    public ArticuloResponse obtener(Long id, boolean esAdministrador) {
        Articulo articulo = buscar(id);
        if (!articulo.isPublicado() && !esAdministrador) {
            throw new RecursoNoEncontradoException("No existe el artículo " + id);
        }
        return ArticuloResponse.desde(articulo);
    }

    @Transactional
    public ArticuloResponse crear(ArticuloRequest datos) {
        String imagen = imagenes.validar("imagen", datos.imagen());
        Articulo articulo = new Articulo();
        copiarDatos(datos, articulo);
        articulo.setImagen(imagen);
        return ArticuloResponse.desde(articulos.save(articulo));
    }

    @Transactional
    public ArticuloResponse actualizar(Long id, ArticuloRequest datos) {
        Articulo articulo = buscar(id);
        String imagen = datos.imagen().trim().equals(articulo.getImagen())
                ? articulo.getImagen() : imagenes.validar("imagen", datos.imagen());
        boolean seEstaPublicando = !articulo.isPublicado() && Boolean.TRUE.equals(datos.publicado());
        copiarDatos(datos, articulo);
        articulo.setImagen(imagen);
        articulo.setActualizadoEn(Instant.now());
        if (seEstaPublicando) {
            articulo.setFechaPublicacion(Instant.now());
        }
        return ArticuloResponse.desde(articulos.save(articulo));
    }

    @Transactional
    public void eliminar(Long id) {
        articulos.delete(buscar(id));
    }

    private Articulo buscar(Long id) {
        return articulos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el artículo " + id));
    }

    private static void copiarDatos(ArticuloRequest datos, Articulo articulo) {
        articulo.setTitulo(datos.titulo().trim());
        articulo.setResumen(datos.resumen().trim());
        // Se normalizan los saltos de línea de Windows para separar bien los párrafos
        articulo.setContenido(datos.contenido().replace("\r\n", "\n").trim());
        articulo.setAutor(datos.autor() == null || datos.autor().isBlank() ? AUTOR_POR_DEFECTO : datos.autor().trim());
        articulo.setPublicado(Boolean.TRUE.equals(datos.publicado()));
    }
}
