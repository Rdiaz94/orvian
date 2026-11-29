// Paquete de las entidades
package com.orvian.api.entity;

// Estados por los que pasa una invitación a un grupo
public enum EstadoInvitacion {
    // Enviada y sin respuesta
    PENDIENTE,
    // La persona la aceptó y entró al grupo
    ACEPTADA,
    // La persona la rechazó
    RECHAZADA,
    // El líder la canceló antes de que respondieran
    CANCELADA
}
