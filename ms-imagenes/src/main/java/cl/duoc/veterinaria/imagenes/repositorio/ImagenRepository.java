package cl.duoc.veterinaria.imagenes.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.duoc.veterinaria.imagenes.dto.ImagenResponse;
import cl.duoc.veterinaria.imagenes.modelo.Imagen;

public interface ImagenRepository extends JpaRepository<Imagen, Long> {

    Optional<Imagen> findByNombre(String nombre);

    /** Datos sin los bytes de la foto (para listar rápido) */
    @Query("select new cl.duoc.veterinaria.imagenes.dto.ImagenResponse(i.nombre, i.nombreOriginal, i.tipo, i.tamano, i.creadaEn) "
            + "from Imagen i order by i.id desc")
    List<ImagenResponse> listarSinDatos();

    @Query("select new cl.duoc.veterinaria.imagenes.dto.ImagenResponse(i.nombre, i.nombreOriginal, i.tipo, i.tamano, i.creadaEn) "
            + "from Imagen i where i.nombre = :nombre")
    Optional<ImagenResponse> buscarInfo(@Param("nombre") String nombre);
}
