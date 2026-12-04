// Utilidades de pruebas de Angular
import { ComponentFixture, TestBed } from '@angular/core/testing';
// Cliente HTTP y su versión de pruebas
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

// Estado de la API
import { EstadoServidor } from '../core/estado-servidor';
// Componente que se prueba
import { AvisoServidor } from './aviso-servidor';

// Pruebas del aviso de servidor despertando
describe('AvisoServidor', () => {
  // Componente en prueba
  let fixture: ComponentFixture<AvisoServidor>;
  // Raíz del componente
  const raiz = (): HTMLElement => fixture.nativeElement as HTMLElement;

  // Crea el componente antes de cada prueba
  beforeEach(() => {
    // Configura Angular
    TestBed.configureTestingModule({ imports: [AvisoServidor], providers: [provideHttpClient(), provideHttpClientTesting()] });
    // Crea el componente
    fixture = TestBed.createComponent(AvisoServidor);
    // Dibuja el componente
    fixture.detectChanges();
  });

  // Sin espera
  it('no muestra nada mientras la API responde con normalidad', () => {
    // No hay aviso
    expect(raiz().querySelector('[role="status"]')).toBeNull();
  });

  // Con espera
  it('muestra el aviso en una región de estado cuando la API está despertando', () => {
    // La API tarda en responder
    TestBed.inject(EstadoServidor).despertando.set(true);
    // Actualiza la pantalla
    fixture.detectChanges();
    // Aparece el aviso
    expect(raiz().querySelector('[role="status"]')).not.toBeNull();
    expect(raiz().textContent).toContain('Conectando con el servidor');
  });
});
