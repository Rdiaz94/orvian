// Paquete de los objetos que viajan entre el cliente y la API
package com.orvian.api.dto;

// Tipo para fechas con hora
import java.time.Instant;

// Entidad de invitaciones
import com.orvian.api.entity.Invitacion;

// Invitación pendiente vista por el líder del grupo
public record InvitacionEnviadaResponse(
        // Identificador de la invitación
        Long id,
        // Correo al que se envió
        String correo,
        // Momento en que se envió
        Instant fechaCreacion) {

    // Convierte la entidad en su versión pública
    public static InvitacionEnviadaResponse desde(Invitacion invitacion) {
        // Copia solo los datos necesarios
        return new InvitacionEnviadaResponse(invitacion.getId(), invitacion.getCorreoInvitado(), invitacion.getFechaCreacion());
    }
}
