// Utilidades de pruebas de Angular
import { ComponentFixture, TestBed } from '@angular/core/testing';

// Servicio de avisos
import { AvisosService } from '../core/avisos.service';
// Componente que se prueba
import { Avisos } from './avisos';

// Pruebas del contenedor de avisos
describe('Avisos', () => {
  // Componente en prueba
  let fixture: ComponentFixture<Avisos>;
  // Raíz del componente
  const raiz = (): HTMLElement => fixture.nativeElement as HTMLElement;

  // Crea el componente antes de cada prueba
  beforeEach(() => {
    // Configura Angular
    TestBed.configureTestingModule({ imports: [Avisos] });
    // Crea el componente
    fixture = TestBed.createComponent(Avisos);
    // Dibuja el componente
    fixture.detectChanges();
  });

  // Mostrar
  it('muestra el texto del aviso en una región que el lector de pantalla anuncia', () => {
    // Muestra un aviso
    TestBed.inject(AvisosService).mostrar('Tarea guardada');
    // Actualiza la pantalla
    fixture.detectChanges();
    // Aparece el texto
    expect(raiz().textContent).toContain('Tarea guardada');
    // Dentro de una región de estado
    expect(raiz().querySelector('[role="status"][aria-live="polite"]')).not.toBeNull();
  });

  // Cerrar
  it('el botón de cerrar quita el aviso', () => {
    // Muestra un aviso
    TestBed.inject(AvisosService).mostrar('Recurso borrado');
    // Actualiza la pantalla
    fixture.detectChanges();
    // Pulsa cerrar
    raiz().querySelector<HTMLButtonElement>('button[aria-label="Cerrar aviso"]')!.click();
    // Actualiza la pantalla
    fixture.detectChanges();
    // Ya no aparece
    expect(raiz().textContent).not.toContain('Recurso borrado');
  });
});
