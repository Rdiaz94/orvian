// Utilidades de Angular
import { Injectable, inject } from '@angular/core';
// Cliente HTTP
import { HttpClient } from '@angular/common/http';
// Tipo de flujo de datos
import { Observable } from 'rxjs';

// Dirección de la API según el entorno
import { environment } from '../../../environments/environment';
// Tipos de datos
import { Grupo, InvitacionEnviada, InvitacionRecibida, Mensaje } from '../modelos';

// Invitaciones a grupos: el líder invita y la persona invitada decide
@Injectable({ providedIn: 'root' })
export class InvitacionApi {
  // Cliente HTTP
  private readonly http = inject(HttpClient);
  // Dirección base de la API
  private readonly base = `${environment.apiUrl}/api`;

  // El líder invita a una persona por su correo; la respuesta es la misma exista o no la cuenta
  invitar(grupoId: number, correo: string): Observable<Mensaje> {
    // Envía el correo a la API
    return this.http.post<Mensaje>(`${this.base}/grupos/${grupoId}/invitaciones`, { correo });
  }

  // El líder consulta las invitaciones pendientes de su grupo
  enviadas(grupoId: number): Observable<InvitacionEnviada[]> {
    // Consulta la API
    return this.http.get<InvitacionEnviada[]>(`${this.base}/grupos/${grupoId}/invitaciones`);
  }

  // El líder cancela una invitación pendiente
  cancelar(grupoId: number, invitacionId: number): Observable<void> {
    // Envía la orden a la API
    return this.http.delete<void>(`${this.base}/grupos/${grupoId}/invitaciones/${invitacionId}`);
  }

  // La persona consulta sus invitaciones pendientes
  recibidas(): Observable<InvitacionRecibida[]> {
    // Consulta la API
    return this.http.get<InvitacionRecibida[]>(`${this.base}/invitaciones`);
  }

  // La persona acepta una invitación y entra al grupo
  aceptar(invitacionId: number): Observable<Grupo> {
    // Envía la orden a la API
    return this.http.post<Grupo>(`${this.base}/invitaciones/${invitacionId}/aceptar`, {});
  }

  // La persona rechaza una invitación
  rechazar(invitacionId: number): Observable<void> {
    // Envía la orden a la API
    return this.http.post<void>(`${this.base}/invitaciones/${invitacionId}/rechazar`, {});
  }
}
