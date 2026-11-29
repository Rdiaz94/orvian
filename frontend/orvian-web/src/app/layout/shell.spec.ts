// Utilidades de pruebas de Angular
import { TestBed } from '@angular/core/testing';
// Cliente HTTP de pruebas
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
// Navegación
import { provideRouter } from '@angular/router';

// Utilidades de pruebas
import { USUARIO_PRUEBA, crearToken } from '../testing/utilidades';
// Estructura que se prueba
import { ShellPage } from './shell';

// Pruebas del menú de las pantallas privadas
describe('ShellPage', () => {
  // Crea la estructura con la sesión de un usuario y devuelve su texto
  function textoDelMenu(rol: 'ESTUDIANTE' | 'ADMIN'): string {
    // Deja la sesión guardada
    sessionStorage.setItem('orvian.sesion', JSON.stringify({ token: crearToken(3600, rol), usuario: { ...USUARIO_PRUEBA, rol } }));
    // Configura Angular
    TestBed.configureTestingModule({ imports: [ShellPage], providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()] });
    // Crea la estructura
    const fixture = TestBed.createComponent(ShellPage);
    // Dibuja el menú
    fixture.detectChanges();
    // Devuelve el texto
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  // Limpia la sesión de cada prueba
  afterEach(() => sessionStorage.clear());

  // Menú del estudiante
  it('no muestra la opción de administración a un estudiante', () => {
    // El estudiante ve el menú común
    const texto = textoDelMenu('ESTUDIANTE');
    // Aparece una opción común
    expect(texto).toContain('Mis tareas');
    // No aparece la administración
    expect(texto).not.toContain('Administración');
  });

  // Menú del administrador
  it('muestra la opción de administración a un administrador', () => {
    // El administrador ve la opción extra
    expect(textoDelMenu('ADMIN')).toContain('Administración');
  });

  // Crea la estructura y responde a la consulta de invitaciones con la cantidad indicada
  function crearConInvitaciones(cantidad: number): HTMLElement {
    // Deja la sesión de un estudiante guardada
    sessionStorage.setItem('orvian.sesion', JSON.stringify({ token: crearToken(3600), usuario: { ...USUARIO_PRUEBA, rol: 'ESTUDIANTE' } }));
    // Configura Angular
    TestBed.configureTestingModule({ imports: [ShellPage], providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()] });
    // Crea la estructura, que consulta las invitaciones al iniciar
    const fixture = TestBed.createComponent(ShellPage);
    fixture.detectChanges();
    // Invitaciones de ejemplo
    const lista = Array.from({ length: cantidad }, (_, i) => ({ id: i + 1, grupoId: 9, grupoNombre: 'Equipo Alfa', invitadoPorNombre: 'Ana', fechaCreacion: '2026-11-20T10:00:00Z' }));
    // Responde a la consulta
    TestBed.inject(HttpTestingController).expectOne((peticion) => peticion.url.endsWith('/api/invitaciones')).flush(lista);
    // Actualiza la pantalla
    fixture.detectChanges();
    // Devuelve la raíz
    return fixture.nativeElement as HTMLElement;
  }

  // Insignia del menú
  it('muestra la cantidad de invitaciones pendientes junto a Grupos', () => {
    // Crea con dos invitaciones
    const raiz = crearConInvitaciones(2);
    // La insignia del menú lateral muestra 2
    expect(raiz.querySelector('.opcion .insignia')?.textContent?.trim()).toBe('2');
  });

  // Sin invitaciones
  it('no muestra insignia si no hay invitaciones pendientes', () => {
    // Crea sin invitaciones
    const raiz = crearConInvitaciones(0);
    // No hay insignia
    expect(raiz.querySelector('.insignia')).toBeNull();
  });
});
