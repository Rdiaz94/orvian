// Paquete de los repositorios
package com.orvian.api.repository;

// Lista de elementos
import java.util.List;
// Contenedor para un valor que puede no existir
import java.util.Optional;

// Carga anticipada de relaciones
import org.springframework.data.jpa.repository.EntityGraph;
// Repositorio base con operaciones de guardado y consulta
import org.springframework.data.jpa.repository.JpaRepository;

// Entidad de invitaciones
import com.orvian.api.entity.Invitacion;
// Estados de una invitación
import com.orvian.api.entity.EstadoInvitacion;

// Acceso a los datos de las invitaciones a grupos
public interface InvitacionRepository extends JpaRepository<Invitacion, Long> {

    // Invitaciones de una persona, por su correo, con el grupo y quien invitó ya cargados
    @EntityGraph(attributePaths = {"grupo", "invitadoPor"})
    List<Invitacion> findByCorreoInvitadoAndEstadoOrderByFechaCreacionDesc(String correoInvitado, EstadoInvitacion estado);

    // Invitaciones de un grupo en un estado dado
    List<Invitacion> findByGrupoIdAndEstadoOrderByFechaCreacionDesc(Long grupoId, EstadoInvitacion estado);

    // Una invitación dirigida a un correo concreto, con el grupo y quien invitó ya cargados
    @EntityGraph(attributePaths = {"grupo", "invitadoPor"})
    Optional<Invitacion> findByIdAndCorreoInvitadoAndEstado(Long id, String correoInvitado, EstadoInvitacion estado);

    // Una invitación de un grupo concreto
    Optional<Invitacion> findByIdAndGrupoIdAndEstado(Long id, Long grupoId, EstadoInvitacion estado);

    // Indica si ya hay una invitación en ese estado para ese correo en ese grupo
    boolean existsByGrupoIdAndCorreoInvitadoAndEstado(Long grupoId, String correoInvitado, EstadoInvitacion estado);

    // Cuenta las invitaciones de un grupo en un estado dado
    long countByGrupoIdAndEstado(Long grupoId, EstadoInvitacion estado);

    // Borra todas las invitaciones de un grupo
    void deleteByGrupoId(Long grupoId);
}
