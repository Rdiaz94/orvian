// Paquete de los objetos que viajan entre el cliente y la API
package com.orvian.api.dto;

// Respuesta con un mensaje de texto para mostrar a la persona
public record MensajeResponse(
        // Texto del mensaje
        String mensaje) {
}
