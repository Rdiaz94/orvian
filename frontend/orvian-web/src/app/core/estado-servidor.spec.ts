// Utilidades de pruebas de Angular
import { TestBed } from '@angular/core/testing';
// Cliente HTTP y su versión de pruebas
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

// Servicio que se prueba
import { EstadoServidor } from './estado-servidor';

// Pruebas de la detección de la API despertando
describe('EstadoServidor', () => {
  // Servicio en prueba
  let servicio: EstadoServidor;
  // Controlador de peticiones simuladas
  let http: HttpTestingController;

  // Configura Angular y usa relojes simulados antes de cada prueba
  beforeEach(() => {
    // Controla el paso del tiempo
    vi.useFakeTimers();
    // Configura el cliente HTTP de pruebas
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    // Obtiene el servicio y el controlador
    servicio = TestBed.inject(EstadoServidor);
    http = TestBed.inject(HttpTestingController);
  });

  // Restaura el reloj real y comprueba que no quedaron peticiones sin atender
  afterEach(() => {
    // Reloj real
    vi.useRealTimers();
    // Verifica las peticiones pendientes
    http.verify();
  });

  // Respuesta rápida
  it('no muestra el aviso si la API responde rápido', () => {
    // Comprueba la API
    servicio.comprobar();
    // Pasa un segundo
    vi.advanceTimersByTime(1000);
    // La API responde
    http.expectOne((peticion) => peticion.url.endsWith('/api/health')).flush({ estado: 'ok' });
    // Pasa más tiempo del umbral
    vi.advanceTimersByTime(10000);
    // Nunca se mostró el aviso
    expect(servicio.despertando()).toBe(false);
  });

  // Respuesta lenta
  it('muestra el aviso si la API tarda más de 4 segundos y lo quita al responder', () => {
    // Comprueba la API
    servicio.comprobar();
    // Pasan 4 segundos sin respuesta
    vi.advanceTimersByTime(4000);
    // Se muestra el aviso
    expect(servicio.despertando()).toBe(true);
    // La API responde
    http.expectOne((peticion) => peticion.url.endsWith('/api/health')).flush({ estado: 'ok' });
    // El aviso desaparece
    expect(servicio.despertando()).toBe(false);
  });

  // Sin repetir
  it('no repite la comprobación mientras hay una en curso', () => {
    // Comprueba dos veces seguidas
    servicio.comprobar();
    servicio.comprobar();
    // Solo hay una petición
    http.expectOne((peticion) => peticion.url.endsWith('/api/health')).flush({ estado: 'ok' });
  });

  // Error
  it('quita el aviso si la API responde con error', () => {
    // Comprueba la API
    servicio.comprobar();
    // Pasan 4 segundos sin respuesta
    vi.advanceTimersByTime(4000);
    // La API responde con un error
    http.expectOne((peticion) => peticion.url.endsWith('/api/health')).flush(null, { status: 503, statusText: 'Service Unavailable' });
    // El aviso desaparece y no se lanza ninguna excepción
    expect(servicio.despertando()).toBe(false);
  });
});
