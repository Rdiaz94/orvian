// Utilidades de pruebas de Angular
import { TestBed } from '@angular/core/testing';

// Componente que se prueba
import { Esqueleto } from './esqueleto';

// Pruebas del marcador de carga
describe('Esqueleto', () => {
  // Crea el componente con la cantidad y el alto indicados
  function crear(cantidad?: number, alto?: string): HTMLElement {
    // Configura Angular
    TestBed.configureTestingModule({ imports: [Esqueleto] });
    // Crea el componente
    const fixture = TestBed.createComponent(Esqueleto);
    // Entrega la cantidad si se indicó
    if (cantidad !== undefined) {
      // Asigna la cantidad
      fixture.componentRef.setInput('cantidad', cantidad);
    }
    // Entrega el alto si se indicó
    if (alto !== undefined) {
      // Asigna el alto
      fixture.componentRef.setInput('alto', alto);
    }
    // Dibuja el componente
    fixture.detectChanges();
    // Devuelve la raíz
    return fixture.nativeElement as HTMLElement;
  }

  // Cantidad y alto
  it('dibuja la cantidad de bloques pedida con el alto indicado', () => {
    // Crea cuatro bloques de 6 rem
    const raiz = crear(4, '6rem');
    // Hay cuatro bloques
    expect(raiz.querySelectorAll('.bloque')).toHaveLength(4);
    // Con el alto pedido
    expect(raiz.querySelector<HTMLElement>('.bloque')!.style.height).toBe('6rem');
  });

  // Accesibilidad
  it('avisa a los lectores de pantalla que se está cargando y oculta los bloques decorativos', () => {
    // Crea con los valores por defecto
    const raiz = crear();
    // Hay tres bloques por defecto
    expect(raiz.querySelectorAll('.bloque')).toHaveLength(3);
    // El texto «Cargando» existe para lectores de pantalla
    expect(raiz.textContent).toContain('Cargando');
    // La región se marca como ocupada
    expect(raiz.querySelector('[role="status"]')?.getAttribute('aria-busy')).toBe('true');
    // Los bloques no se anuncian
    expect(raiz.querySelector('.bloque')?.getAttribute('aria-hidden')).toBe('true');
  });
});
