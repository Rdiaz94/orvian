// Utilidades de pruebas de Angular
import { ComponentFixture, TestBed } from '@angular/core/testing';
// Navegación
import { provideRouter } from '@angular/router';

// Contacto configurado
import { environment } from '../../../environments/environment';
// Pantalla que se prueba
import { PrivacidadPage } from './privacidad';

// Pruebas de la pantalla de política de privacidad
describe('PrivacidadPage', () => {
  // Componente en prueba
  let fixture: ComponentFixture<PrivacidadPage>;
  // Texto de la pantalla
  const texto = (): string => (fixture.nativeElement as HTMLElement).textContent ?? '';

  // Configura Angular antes de cada prueba
  beforeEach(async () => {
    // Configura el componente y las rutas
    await TestBed.configureTestingModule({ imports: [PrivacidadPage], providers: [provideRouter([])] }).compileComponents();
    // Crea el componente
    fixture = TestBed.createComponent(PrivacidadPage);
    // Dibuja la pantalla
    fixture.detectChanges();
  });

  // Encabezado
  it('muestra el título, la versión y la fecha', () => {
    // Título de la pantalla
    expect(texto()).toContain('Política de privacidad');
    // Versión vigente
    expect(texto()).toContain('Versión 1.0');
    // Fecha de actualización
    expect(texto()).toContain('Última actualización');
  });

  // Secciones
  it('incluye las nueve secciones de la política', () => {
    // Títulos esperados
    for (const titulo of ['1. Quién es el responsable', '2. Qué datos recopilamos', '3. Para qué los usamos', '4. Quién puede ver tus datos', '5. Cómo los protegemos', '6. Cuánto tiempo los conservamos', '7. Tus derechos', '8. Tu consentimiento', '9. Cambios en esta política']) {
      // Cada título aparece
      expect(texto()).toContain(titulo);
    }
  });

  // Marco legal
  it('menciona la Ley 29733 y a la autoridad de protección de datos', () => {
    // Norma aplicable
    expect(texto()).toContain('Ley N.° 29733');
    // Autoridad ante la que se puede reclamar
    expect(texto()).toContain('Autoridad Nacional de Protección de Datos Personales');
  });

  // Transparencia
  it('informa que los administradores ven la lista de usuarios', () => {
    // Quién puede ver qué
    expect(texto()).toContain('Los administradores de la plataforma pueden ver la lista de usuarios');
  });

  // Contacto
  it('indica cómo ejercer los derechos según el contacto configurado', () => {
    // Si hay contacto configurado, se muestra; si no, se remite al docente
    expect(texto()).toContain(environment.contactoPrivacidad || 'docente responsable del curso');
  });
});
