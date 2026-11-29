// Tipos de formularios reactivos
import { AbstractControl, ValidationErrors } from '@angular/forms';

// Contraseñas y palabras comunes, simplificadas: minúsculas, sin tildes ni símbolos. Es la misma lista que usa el backend, que es quien decide en última instancia
const COMUNES = new Set<string>(['password', '123456', '12345678', '123456789', '1234567890', '12345', '1234567', '1234', '111111', '000000', '123123', '654321', '666666', '121212', '112233', '123321', '987654321', '11111111', '12341234', '1q2w3e4r', '1qaz2wsx', '1q2w3e', 'qwerty', 'qwertyuiop', 'qwerty123', 'qwe123', '123qwe', 'qazwsx', 'zxcvbnm', 'zxcvbn', 'asdfgh', 'asdfghjkl', 'asdf1234', 'abc123', 'abc12345', 'abcd1234', 'iloveyou', 'letmein', 'welcome', 'monkey', 'dragon', 'football', 'baseball', 'soccer', 'master', 'shadow', 'sunshine', 'princess', 'superman', 'batman', 'michael', 'jordan', 'charlie', 'jessica', 'daniel', 'andrew', 'hunter', 'trustno1', 'starwars', 'computer', 'freedom', 'summer', 'whatever', 'login', 'admin', 'admin123', 'administrator', 'root', 'user', 'guest', 'test', 'test123', 'changeme', 'secret', 'default', 'pass', 'pass123', 'contrasena', 'clave', 'hola', 'hola123', 'holamundo', 'holahola', 'estudiante', 'universidad', 'usuario', 'orvian', 'correo', 'peru', 'lima', 'amor', 'teamo', 'tequiero', 'bienvenido', 'bienvenida', 'futbol', 'barcelona', 'realmadrid', 'alianzalima', 'universitario']);
// Una palabra común solo cuenta como raíz si tiene al menos este largo
const LARGO_MINIMO_RAIZ = 4;
// Si la contraseña es una palabra común con a lo sumo estos caracteres más, sigue siendo fácil de adivinar
const RESTO_MAXIMO = 4;
// Largo mínimo para considerar una repetición o una secuencia
const LARGO_MINIMO_PATRON = 6;
// Reemplazos típicos de símbolos y números por letras
const REEMPLAZOS: Record<string, string> = { '@': 'a', '4': 'a', '$': 's', '5': 's', '0': 'o', '1': 'i', '3': 'e', '7': 't' };
// Texto de cada nivel de fortaleza
const ETIQUETAS = { 1: 'Débil', 2: 'Aceptable', 3: 'Buena', 4: 'Fuerte' } as const;

// Resultado de evaluar una contraseña
export interface Fortaleza {
  // De 0 (muy débil o común) a 4 (fuerte)
  puntaje: 0 | 1 | 2 | 3 | 4;
  // Texto que se muestra; vacío si no hay contraseña
  etiqueta: string;
  // Consejos para mejorarla
  sugerencias: string[];
}

// Pasa a minúsculas, quita tildes y símbolos y, opcionalmente, deshace los reemplazos típicos
function simplificar(texto: string, deshacerReemplazos: boolean): string {
  // Quita las tildes y pasa a minúsculas
  const limpio = texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  // Resultado
  let resultado = '';
  // Recorre cada carácter
  for (const original of limpio) {
    // Deshace el reemplazo si corresponde
    const letra = deshacerReemplazos ? (REEMPLAZOS[original] ?? original) : original;
    // Solo se conservan letras y números
    if (/[a-z0-9]/.test(letra)) {
      // Agrega el carácter
      resultado += letra;
    }
  }
  // Devuelve el texto simplificado
  return resultado;
}

// Indica si el texto es una palabra común o una palabra común con muy pocos caracteres más
function coincide(texto: string): boolean {
  // Coincidencia exacta
  if (COMUNES.has(texto)) {
    // Es común
    return true;
  }
  // Coincidencia con una raíz común y pocos caracteres adicionales
  for (const raiz of COMUNES) {
    // La raíz debe ser lo bastante larga y el resto, corto
    if (raiz.length >= LARGO_MINIMO_RAIZ && texto.includes(raiz) && texto.length - raiz.length <= RESTO_MAXIMO) {
      // Es una variante de una común
      return true;
    }
  }
  // No se parece a ninguna común
  return false;
}

// Indica si el texto es un mismo carácter repetido o una secuencia ascendente o descendente
function esRepeticionOSecuencia(texto: string): boolean {
  // Los textos cortos no se evalúan
  if (texto.length < LARGO_MINIMO_PATRON) {
    // No es un patrón
    return false;
  }
  // Diferencia entre los dos primeros caracteres
  const paso = texto.charCodeAt(1) - texto.charCodeAt(0);
  // Solo hay repetición si la diferencia es cero y secuencia si es uno o menos uno
  if (paso !== 0 && paso !== 1 && paso !== -1) {
    // No es un patrón
    return false;
  }
  // Todas las diferencias deben ser iguales
  for (let i = 1; i < texto.length - 1; i++) {
    // Si alguna cambia, no es un patrón
    if (texto.charCodeAt(i + 1) - texto.charCodeAt(i) !== paso) {
      // No es un patrón
      return false;
    }
  }
  // Es una repetición o una secuencia
  return true;
}

// Indica si una contraseña es fácil de adivinar
export function esComun(clave: string): boolean {
  // Un valor vacío lo rechazan otras validaciones
  if (!clave.trim()) {
    // No se considera común aquí
    return false;
  }
  // Versión simplificada: sin tildes, mayúsculas ni símbolos
  const simple = simplificar(clave, false);
  // Versión que además deshace los reemplazos típicos
  const disfrazada = simplificar(clave, true);
  // Una contraseña hecha solo de símbolos no tiene contenido
  if (simple === '') {
    // Es débil
    return true;
  }
  // Una repetición o una secuencia simple es débil
  if (esRepeticionOSecuencia(simple)) {
    // Es débil
    return true;
  }
  // Es débil si coincide con una común en cualquiera de las dos versiones
  return coincide(simple) || coincide(disfrazada);
}

// Validador de formularios: marca el campo con el error «comun» si la contraseña es fácil de adivinar
export function noEsComun(control: AbstractControl): ValidationErrors | null {
  // Valor actual del campo
  const valor = String(control.value ?? '');
  // Si es común, se informa el error
  return esComun(valor) ? { comun: true } : null;
}

// Evalúa qué tan fuerte es una contraseña, solo como guía para quien la escribe
export function evaluarContrasena(clave: string): Fortaleza {
  // Sin contraseña no se muestra nada
  if (!clave) {
    // Resultado vacío
    return { puntaje: 0, etiqueta: '', sugerencias: [] };
  }
  // Las contraseñas comunes se rechazan con un aviso claro
  if (esComun(clave)) {
    // Resultado de contraseña común
    return { puntaje: 0, etiqueta: 'Muy común', sugerencias: ['Es una contraseña muy común o predecible: elige otra.'] };
  }
  // Cantidad de caracteres
  const largo = clave.length;
  // Tipos de caracteres distintos: minúsculas, mayúsculas, números y símbolos
  const variedad = [/[a-z]/, /[A-Z]/, /[0-9]/, /[^A-Za-z0-9]/].filter((patron) => patron.test(clave)).length;
  // Con menos de 8 caracteres no cumple el mínimo
  if (largo < 8) {
    // Resultado de contraseña muy débil
    return { puntaje: 0, etiqueta: 'Muy débil', sugerencias: ['Usa al menos 8 caracteres.'] };
  }
  // Nivel de partida
  let puntaje: 1 | 2 | 3 | 4 = 1;
  // Más largo y con variedad sube un nivel
  if (largo >= 10 && variedad >= 2) {
    // Aceptable
    puntaje = 2;
  }
  // Todavía más largo y variado sube otro nivel
  if (largo >= 12 && variedad >= 3) {
    // Buena
    puntaje = 3;
  }
  // Muy largo o largo y variado es fuerte
  if ((largo >= 14 && variedad >= 3) || largo >= 20) {
    // Fuerte
    puntaje = 4;
  }
  // Consejos para mejorar
  const sugerencias: string[] = [];
  // Si es corta, se sugiere alargarla
  if (largo < 12) {
    // Agrega el consejo
    sugerencias.push('Usa 12 o más caracteres.');
  }
  // Si es poco variada, se sugiere combinar tipos de caracteres
  if (variedad < 3) {
    // Agrega el consejo
    sugerencias.push('Combina mayúsculas, minúsculas, números y símbolos.');
  }
  // Devuelve el resultado con a lo sumo dos consejos
  return { puntaje, etiqueta: ETIQUETAS[puntaje], sugerencias: sugerencias.slice(0, 2) };
}
