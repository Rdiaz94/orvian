// Paquete de los controladores de la capa de presentación
package com.orvian.api.controller;

// Lista de elementos
import java.util.List;

// Estados HTTP
import org.springframework.http.HttpStatus;
// Respuesta HTTP con estado y cuerpo
import org.springframework.http.ResponseEntity;
// Inyecta el usuario autenticado en el método
import org.springframework.security.core.annotation.AuthenticationPrincipal;
// Token JWT ya validado
import org.springframework.security.oauth2.jwt.Jwt;
// Anotación para responder a peticiones DELETE
import org.springframework.web.bind.annotation.DeleteMapping;
// Anotación para responder a peticiones GET
import org.springframework.web.bind.annotation.GetMapping;
// Anotación que toma un valor de la ruta
import org.springframework.web.bind.annotation.PathVariable;
// Anotación para responder a peticiones POST
import org.springframework.web.bind.annotation.PostMapping;
// Anotación que toma el cuerpo JSON de la petición
import org.springframework.web.bind.annotation.RequestBody;
// Anotación que agrupa las rutas bajo un prefijo común
import org.springframework.web.bind.annotation.RequestMapping;
// Anotación que indica que la clase responde con JSON
import org.springframework.web.bind.annotation.RestController;

// Datos públicos del grupo
import com.orvian.api.dto.GrupoResponse;
// Datos de entrada con el correo de la persona
import com.orvian.api.dto.IntegranteRequest;
// Invitación vista por el líder
import com.orvian.api.dto.InvitacionEnviadaResponse;
// Invitación vista por la persona invitada
import com.orvian.api.dto.InvitacionRecibidaResponse;
// Respuesta con un mensaje
import com.orvian.api.dto.MensajeResponse;
// Obtiene quién hace la petición
import com.orvian.api.security.Identidad;
// Servicio de invitaciones
import com.orvian.api.service.InvitacionService;
// Anotación que activa la validación del cuerpo recibido
import jakarta.validation.Valid;

// Declara el controlador REST de las invitaciones a grupos
@RestController
// Todas las rutas de esta clase empiezan con /api
@RequestMapping("/api")
// Clase que expone el envío, la consulta y la respuesta a invitaciones
public class InvitacionController {

    // Servicio con la lógica de negocio
    private final InvitacionService invitacionService;

    // Spring entrega el servicio por el constructor
    public InvitacionController(InvitacionService invitacionService) {
        // Guarda el servicio
        this.invitacionService = invitacionService;
    }

    // Responde a POST /api/grupos/{id}/invitaciones
    @PostMapping("/grupos/{id}/invitaciones")
    // El líder invita a una persona por su correo; responde 202 siempre igual, exista o no la cuenta
    public ResponseEntity<MensajeResponse> invitar(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @Valid @RequestBody IntegranteRequest datos) {
        // Delega la lógica en el servicio
        MensajeResponse mensaje = invitacionService.invitar(Identidad.idDe(token), id, datos);
        // Responde 202 Accepted: la invitación queda pendiente de respuesta
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mensaje);
    }

    // Responde a GET /api/grupos/{id}/invitaciones
    @GetMapping("/grupos/{id}/invitaciones")
    // El líder ve las invitaciones pendientes de su grupo
    public List<InvitacionEnviadaResponse> enviadas(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        // El usuario sale del token
        return invitacionService.listarEnviadas(Identidad.idDe(token), id);
    }

    // Responde a DELETE /api/grupos/{id}/invitaciones/{invitacionId}
    @DeleteMapping("/grupos/{id}/invitaciones/{invitacionId}")
    // El líder cancela una invitación pendiente
    public ResponseEntity<Void> cancelar(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @PathVariable Long invitacionId) {
        // Delega la lógica en el servicio
        invitacionService.cancelar(Identidad.idDe(token), id, invitacionId);
        // Responde 204 No Content
        return ResponseEntity.noContent().build();
    }

    // Responde a GET /api/invitaciones
    @GetMapping("/invitaciones")
    // La persona ve sus invitaciones pendientes
    public List<InvitacionRecibidaResponse> recibidas(@AuthenticationPrincipal Jwt token) {
        // El usuario sale del token
        return invitacionService.listarRecibidas(Identidad.idDe(token));
    }

    // Responde a POST /api/invitaciones/{id}/aceptar
    @PostMapping("/invitaciones/{id}/aceptar")
    // La persona acepta una invitación y entra al grupo
    public GrupoResponse aceptar(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        // El usuario sale del token
        return invitacionService.aceptar(Identidad.idDe(token), id);
    }

    // Responde a POST /api/invitaciones/{id}/rechazar
    @PostMapping("/invitaciones/{id}/rechazar")
    // La persona rechaza una invitación
    public ResponseEntity<Void> rechazar(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        // Delega la lógica en el servicio
        invitacionService.rechazar(Identidad.idDe(token), id);
        // Responde 204 No Content
        return ResponseEntity.noContent().build();
    }
}
