// Paquete de los objetos que viajan entre el cliente y la API
package com.orvian.api.dto;

// Tipo para fechas con hora
import java.time.Instant;

// Entidad de invitaciones
import com.orvian.api.entity.Invitacion;

// Invitación pendiente vista por la persona invitada
public record InvitacionRecibidaResponse(
        // Identificador de la invitación
        Long id,
        // Identificador del grupo
        Long grupoId,
        // Nombre del grupo
        String grupoNombre,
        // Nombre de quien invitó; nunca su correo
        String invitadoPorNombre,
        // Momento en que se envió
        Instant fechaCreacion) {

    // Convierte la entidad en su versión pública
    public static InvitacionRecibidaResponse desde(Invitacion invitacion) {
        // Copia solo los datos necesarios
        return new InvitacionRecibidaResponse(invitacion.getId(), invitacion.getGrupo().getId(), invitacion.getGrupo().getNombre(), invitacion.getInvitadoPor().getNombre(), invitacion.getFechaCreacion());
    }
}
