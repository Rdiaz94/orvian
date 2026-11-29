// Utilidades de Angular
import { Injectable, computed, inject, signal } from '@angular/core';
// Tipo de flujo de datos y operador que reacciona sin cambiar el resultado
import { Observable, tap } from 'rxjs';

// Servicio de invitaciones
import { InvitacionApi } from './api/invitacion.service';
// Tipos de datos
import { Grupo, InvitacionRecibida } from './modelos';

// Guarda las invitaciones pendientes de la persona para que el menú y la pantalla de grupos muestren lo mismo
@Injectable({ providedIn: 'root' })
export class InvitacionesStore {
  // Servicio de invitaciones
  private readonly api = inject(InvitacionApi);

  // Invitaciones pendientes
  readonly pendientes = signal<InvitacionRecibida[]>([]);
  // Cantidad de invitaciones pendientes, para la insignia del menú
  readonly cantidad = computed(() => this.pendientes().length);

  // Consulta las invitaciones pendientes; si falla, el menú simplemente no muestra insignia
  cargar(): void {
    // Consulta la API
    this.api.recibidas().subscribe({ next: (lista) => this.pendientes.set(lista), error: () => undefined });
  }

  // Acepta una invitación, la quita de la lista y devuelve el grupo al que entró
  aceptar(id: number): Observable<Grupo> {
    // Envía la orden y, si sale bien, quita la invitación
    return this.api.aceptar(id).pipe(tap(() => this.quitar(id)));
  }

  // Rechaza una invitación y la quita de la lista
  rechazar(id: number): Observable<void> {
    // Envía la orden y, si sale bien, quita la invitación
    return this.api.rechazar(id).pipe(tap(() => this.quitar(id)));
  }

  // Vacía la lista, por ejemplo al cerrar sesión, para que no se vea en la cuenta siguiente
  limpiar(): void {
    // Borra las invitaciones guardadas
    this.pendientes.set([]);
  }

  // Quita una invitación de la lista
  private quitar(id: number): void {
    // Conserva todas menos la indicada
    this.pendientes.update((lista) => lista.filter((invitacion) => invitacion.id !== id));
  }
}
