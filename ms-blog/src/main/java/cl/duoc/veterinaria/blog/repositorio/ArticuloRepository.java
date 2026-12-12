package cl.duoc.veterinaria.blog.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.veterinaria.blog.modelo.Articulo;

public interface ArticuloRepository extends JpaRepository<Articulo, Long> {

    List<Articulo> findByPublicadoTrueOrderByFechaPublicacionDesc();

    List<Articulo> findAllByOrderByFechaPublicacionDesc();
}
