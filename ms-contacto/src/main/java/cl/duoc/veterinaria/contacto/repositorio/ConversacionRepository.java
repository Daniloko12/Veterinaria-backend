package cl.duoc.veterinaria.contacto.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.duoc.veterinaria.contacto.modelo.Conversacion;
import cl.duoc.veterinaria.contacto.modelo.EstadoConversacion;

public interface ConversacionRepository extends JpaRepository<Conversacion, Long> {

    /** Conversaciones de un cliente: las de su cuenta y las que escribió como invitado con su correo */
    @Query("select c from Conversacion c where c.usuarioId = :usuarioId "
            + "or (c.usuarioId is null and lower(c.clienteCorreo) = lower(:correo)) order by c.actualizadaEn desc")
    List<Conversacion> buscarDelCliente(@Param("usuarioId") Long usuarioId, @Param("correo") String correo);

    List<Conversacion> findAllByOrderByActualizadaEnDesc();

    long countByEstado(EstadoConversacion estado);

    long countByNoLeidosPersonalGreaterThan(int cantidad);
}
