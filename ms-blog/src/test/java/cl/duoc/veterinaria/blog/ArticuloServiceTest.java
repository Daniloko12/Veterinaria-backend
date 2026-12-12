package cl.duoc.veterinaria.blog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import cl.duoc.veterinaria.blog.dto.ArticuloRequest;
import cl.duoc.veterinaria.blog.dto.ArticuloResponse;
import cl.duoc.veterinaria.blog.excepcion.RecursoNoEncontradoException;
import cl.duoc.veterinaria.blog.modelo.Articulo;
import cl.duoc.veterinaria.blog.repositorio.ArticuloRepository;
import cl.duoc.veterinaria.blog.servicio.ArticuloService;
import cl.duoc.veterinaria.blog.servicio.ImagenesClient;

/** Pruebas de las reglas del blog (la base de datos y ms-imagenes son mocks) */
class ArticuloServiceTest {

    private final ArticuloRepository articulos = mock(ArticuloRepository.class);
    private final ImagenesClient imagenes = mock(ImagenesClient.class);
    private final ArticuloService servicio = new ArticuloService(articulos, imagenes);

    private Articulo borrador() {
        Articulo articulo = new Articulo();
        articulo.setTitulo("Borrador");
        articulo.setResumen("Resumen");
        articulo.setContenido("Texto");
        articulo.setImagen("/api/imagenes/foto.webp");
        articulo.setAutor("Equipo Veterinaria San Marcos");
        articulo.setPublicado(false);
        articulo.setFechaPublicacion(Instant.parse("2026-01-01T00:00:00Z"));
        return articulo;
    }

    @Test
    void unVisitanteNoPuedeVerUnBorrador() {
        when(articulos.findById(5L)).thenReturn(Optional.of(borrador()));

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtener(5L, false));
    }

    @Test
    void alPublicarUnBorradorLaFechaPasaASerLaDeHoy() {
        Articulo articulo = borrador();
        when(articulos.findById(5L)).thenReturn(Optional.of(articulo));
        when(articulos.save(any(Articulo.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ArticuloResponse publicado = servicio.actualizar(5L, new ArticuloRequest("Borrador", "Resumen", "Texto",
                "/api/imagenes/foto.webp", "", true));

        assertTrue(publicado.publicado());
        assertTrue(articulo.getFechaPublicacion().isAfter(Instant.parse("2026-01-01T00:00:00Z")));
        assertEquals(ArticuloService.AUTOR_POR_DEFECTO, publicado.autor());
    }
}
