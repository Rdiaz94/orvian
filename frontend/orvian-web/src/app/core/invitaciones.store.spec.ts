// Utilidades de pruebas de Angular
import { TestBed } from '@angular/core/testing';
// Cliente HTTP y su versión de pruebas
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

// Almacén que se prueba
import { InvitacionesStore } from './invitaciones.store';
// Tipos de datos
import { InvitacionRecibida } from './modelos';

// Invitación de ejemplo
function crearInvitacion(id: number): InvitacionRecibida {
  // Invitación base
  return { id, grupoId: 9, grupoNombre: 'Equipo Alfa', invitadoPorNombre: 'Ana Pérez', fechaCreacion: '2026-11-20T10:00:00Z' };
}

// Pruebas del almacén de invitaciones pendientes
describe('InvitacionesStore', () => {
  // Almacén en prueba
  let store: InvitacionesStore;
  // Controlador de peticiones simuladas
  let http: HttpTestingController;

  // Configura Angular antes de cada prueba
  beforeEach(() => {
    // Configura el cliente HTTP de pruebas
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    // Obtiene el almacén y el controlador
    store = TestBed.inject(InvitacionesStore);
    http = TestBed.inject(HttpTestingController);
  });

  // Comprueba que no quedaron peticiones sin atender
  afterEach(() => http.verify());

  // Carga y carga
  it('guarda las invitaciones que devuelve la API y cuenta cuántas son', () => {
    // Pide las invitaciones
    store.cargar();
    // La API responde con dos
    http.expectOne((peticion) => peticion.url.endsWith('/api/invitaciones')).flush([crearInvitacion(1), crearInvitacion(2)]);
    // Quedan guardadas y contadas
    expect(store.pendientes()).toHaveLength(2);
    expect(store.cantidad()).toBe(2);
  });

  // Aceptar
  it('al aceptar quita la invitación y devuelve el grupo', () => {
    // Parte con dos invitaciones
    store.pendientes.set([crearInvitacion(1), crearInvitacion(2)]);
    // Grupo recibido
    let recibido: number | null = null;
    // Acepta la primera
    store.aceptar(1).subscribe((grupo) => (recibido = grupo.id));
    // La API responde con el grupo
    http.expectOne((peticion) => peticion.method === 'POST' && peticion.url.endsWith('/api/invitaciones/1/aceptar')).flush({ id: 9, nombre: 'Equipo Alfa', descripcion: null, cursoId: null, cursoNombre: null, miRol: 'MIEMBRO' });
    // Se devolvió el grupo y solo queda la otra invitación
    expect(recibido).toBe(9);
    expect(store.pendientes().map((invitacion) => invitacion.id)).toEqual([2]);
  });

  // Rechazar
  it('al rechazar quita la invitación', () => {
    // Parte con una invitación
    store.pendientes.set([crearInvitacion(1)]);
    // Rechaza
    store.rechazar(1).subscribe();
    // La API responde sin contenido
    http.expectOne((peticion) => peticion.method === 'POST' && peticion.url.endsWith('/api/invitaciones/1/rechazar')).flush(null, { status: 204, statusText: 'No Content' });
    // No queda ninguna
    expect(store.cantidad()).toBe(0);
  });

  // Limpiar
  it('al limpiar vacía la lista para que no se vea en la cuenta siguiente', () => {
    // Parte con una invitación
    store.pendientes.set([crearInvitacion(1)]);
    // Limpia
    store.limpiar();
    // No queda ninguna
    expect(store.pendientes()).toEqual([]);
  });
});
