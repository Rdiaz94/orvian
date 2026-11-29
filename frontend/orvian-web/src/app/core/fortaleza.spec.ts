// Funciones que se prueban
import { esComun, evaluarContrasena, noEsComun } from './fortaleza';
// Control de formulario para probar el validador
import { FormControl } from '@angular/forms';

// Pruebas de la evaluación de contraseñas
describe('fortaleza', () => {
  // Contraseñas de la lista
  it('detecta las contraseñas más comunes', () => {
    // Cada una debe ser común
    for (const clave of ['password', '12345678', 'qwertyuiop', 'iloveyou']) {
      // Es común
      expect(esComun(clave)).toBe(true);
    }
  });

  // Variantes disfrazadas
  it('detecta variantes con símbolos, números y tildes', () => {
    // Cada una debe ser común
    for (const clave of ['P@ssw0rd', '@qwerty@25', 'Password123', 'Contraseña2026', 'qwerty123']) {
      // Es común
      expect(esComun(clave)).toBe(true);
    }
  });

  // Patrones simples
  it('detecta repeticiones y secuencias', () => {
    // Cada una debe ser común
    for (const clave of ['aaaaaaaa', 'abcdefgh', '87654321', '!!!!!!!!']) {
      // Es común
      expect(esComun(clave)).toBe(true);
    }
  });

  // Contraseñas razonables
  it('acepta contraseñas razonables, incluidas las de demostración', () => {
    // Cada una debe aceptarse
    for (const clave of ['Tormenta-Azul-47', 'Cuaderno!Verde92', 'Clave-nueva-987', 'Nueva-12345', 'Clave-123456', 'Clave-654321', 'Monkey-Island-2024!']) {
      // No es común
      expect(esComun(clave)).toBe(false);
    }
  });

  // Sin contraseña
  it('no muestra nada si la contraseña está vacía', () => {
    // Resultado vacío
    expect(evaluarContrasena('')).toEqual({ puntaje: 0, etiqueta: '', sugerencias: [] });
  });

  // Niveles
  it('califica con el nivel que corresponde a su largo y variedad', () => {
    // 12 caracteres con 4 tipos: buena
    expect(evaluarContrasena('Clave-123456')).toMatchObject({ puntaje: 3, etiqueta: 'Buena' });
    // 16 caracteres con 4 tipos: fuerte
    expect(evaluarContrasena('Tormenta-Azul-47')).toMatchObject({ puntaje: 4, etiqueta: 'Fuerte' });
  });

  // Débil con consejos
  it('califica como débil una contraseña corta y poco variada, con consejos', () => {
    // Resultado de una contraseña de 9 caracteres
    const resultado = evaluarContrasena('abcdefgh1');
    // Es débil
    expect(resultado).toMatchObject({ puntaje: 1, etiqueta: 'Débil' });
    // Y trae al menos un consejo
    expect(resultado.sugerencias.length).toBeGreaterThan(0);
  });

  // Muy corta
  it('califica como muy débil una contraseña de menos de 8 caracteres', () => {
    // Resultado
    expect(evaluarContrasena('abc')).toMatchObject({ puntaje: 0, etiqueta: 'Muy débil' });
  });

  // Validador
  it('el validador marca el error «comun» solo en contraseñas comunes', () => {
    // Una común produce el error
    expect(noEsComun(new FormControl('Password123'))).toEqual({ comun: true });
    // Una razonable no
    expect(noEsComun(new FormControl('Tormenta-Azul-47'))).toBeNull();
  });
});
