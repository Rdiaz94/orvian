// Utilidades de pruebas de Angular
import { ComponentFixture, TestBed } from '@angular/core/testing';

// Componente que se prueba
import { MedidorClave } from './medidor-clave';

// Pruebas del medidor de fortaleza
describe('MedidorClave', () => {
  // Componente en prueba
  let fixture: ComponentFixture<MedidorClave>;
  // Raíz del componente
  const raiz = (): HTMLElement => fixture.nativeElement as HTMLElement;

  // Crea el componente con una contraseña
  function crear(clave: string): void {
    // Configura Angular
    TestBed.configureTestingModule({ imports: [MedidorClave] });
    // Crea el componente
    fixture = TestBed.createComponent(MedidorClave);
    // Entrega la contraseña
    fixture.componentRef.setInput('clave', clave);
    // Dibuja el componente
    fixture.detectChanges();
  }

  // Sin contraseña
  it('no muestra nada si la contraseña está vacía', () => {
    // Crea con la contraseña vacía
    crear('');
    // No hay medidor
    expect(raiz().querySelector('.medidor')).toBeNull();
  });

  // Contraseña fuerte
  it('rellena las cuatro barras y muestra «Fuerte» con una contraseña fuerte', () => {
    // Crea con una contraseña fuerte
    crear('Tormenta-Azul-47');
    // Las cuatro barras están llenas
    expect(raiz().querySelectorAll('.barra.llena')).toHaveLength(4);
    // El nivel aparece en texto
    expect(raiz().textContent).toContain('Fuerte');
  });

  // Contraseña común
  it('avisa con texto y sin barras llenas si la contraseña es común', () => {
    // Crea con una contraseña común
    crear('Password123');
    // Ninguna barra está llena
    expect(raiz().querySelectorAll('.barra.llena')).toHaveLength(0);
    // Se avisa en texto
    expect(raiz().textContent).toContain('Muy común');
  });
});
