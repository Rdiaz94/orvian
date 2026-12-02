// Genera el archivo de entorno de Netlify a partir de variables de entorno, para no escribir direcciones ni datos de contacto en el código
import { writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

// Dirección de la API en Render, sin espacios y sin barras al final
const api = (process.env.ORVIAN_API_URL ?? '').trim().replace(/\/+$/, '');
// Contacto para ejercer los derechos sobre los datos personales; es opcional
const contacto = (process.env.ORVIAN_CONTACTO_PRIVACIDAD ?? '').trim();

// La API debe ser una dirección https sin ruta, por ejemplo https://orvian-api.onrender.com
if (!/^https:\/\/[A-Za-z0-9.-]+(:\d+)?$/.test(api)) {
  // Explica el problema y detiene la compilación para no publicar un sitio mal configurado
  console.error('Falta la variable ORVIAN_API_URL o no es válida. Debe ser una dirección https sin barra final, por ejemplo https://orvian-api.onrender.com');
  process.exit(1);
}
// El contacto, si existe, debe parecer un correo electrónico
if (contacto !== '' && !/^[^\s@'"<>]+@[^\s@'"<>]+\.[^\s@'"<>]+$/.test(contacto)) {
  // Explica el problema y detiene la compilación
  console.error('ORVIAN_CONTACTO_PRIVACIDAD debe ser un correo electrónico válido o quedar vacío.');
  process.exit(1);
}

// Carpeta donde está este script
const carpeta = dirname(fileURLToPath(import.meta.url));
// Archivo que se va a generar
const destino = join(carpeta, '..', 'src', 'environments', 'environment.netlify.ts');
// Contenido: JSON.stringify escapa los textos de forma segura
const contenido = `// Archivo generado por scripts/generar-entorno-netlify.mjs; no se edita ni se sube a Git
export const environment = {
  // Dirección de la API en Render
  apiUrl: ${JSON.stringify(api)},
  // En Netlify las direcciones son limpias (/tareas) porque una regla de redirección sirve siempre index.html
  usarHash: false,
  // Contacto para ejercer los derechos sobre los datos personales
  contactoPrivacidad: ${JSON.stringify(contacto)},
};
`;
// Escribe el archivo
writeFileSync(destino, contenido);
// Informa el resultado sin mostrar nada sensible
console.log(`Entorno de Netlify generado. API: ${api}`);
