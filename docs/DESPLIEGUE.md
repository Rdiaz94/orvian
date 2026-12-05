# Guía de despliegue de Orvian

Documentamos aquí cómo hemos publicamos Orvian: el frontend en **Netlify** y la API con su base de datos en **Render**. Ambos se construyen desde este mismo repositorio y se redespliegan solos en cada `git push` a la rama `main`.

| Parte | Plataforma | Dirección |
|---|---|---|
| Aplicación (Angular) | Netlify | https://orvian-rdiaz94.netlify.app |
| API (Spring Boot, Docker) | Render | https://orvian-api-04ce.onrender.com |
| Base de datos | PostgreSQL de Render | Red interna, sin dirección pública |

```mermaid
flowchart LR
    U["Navegador"] -->|"HTTPS"| N["Netlify<br/>Angular compilado"]
    U -->|"HTTPS · JSON · Bearer JWT"| R["Render<br/>Docker · Spring Boot 3.5"]
    R -->|"red interna"| D[("PostgreSQL<br/>gestionado por Render")]
```

## Principio: nada de lo que cambia entre entornos está en el código

| Lo que cambia | En desarrollo | En producción | Dónde se decide |
|---|---|---|---|
| Dirección de la API | `http://localhost:8080` | `https://orvian-api-04ce.onrender.com` | Variable `ORVIAN_API_URL` en Netlify |
| Orígenes CORS | `http://localhost:4200` | `https://orvian-rdiaz94.netlify.app` | Variable `ORVIAN_CORS_ORIGENES` en Render |
| Puerto de la API | 8080 | El que asigna Render | Variable `PORT` |
| Base de datos | PostgreSQL local | PostgreSQL de Render | Variables `ORVIAN_DB_*` |
| Secreto de los tokens | `application-local.properties` | Generado por Render | Variable `ORVIAN_JWT_SECRETO` |
| Swagger | Encendido | Apagado | Perfil `prod` |

## 1. API y base de datos en Render

Archivos involucrados: `render.yaml` (raíz) y `backend/orvian-api/Dockerfile`.

1. En Render: **Blueprints → New Blueprint Instance**, conectar el repositorio y elegir la rama `main`. Dejar vacía la ruta del Blueprint (por defecto busca `render.yaml` en la raíz).
2. Escribir un nombre para el Blueprint y el valor de `ORVIAN_CORS_ORIGENES`: la dirección exacta del frontend, con `https`, sin barra final y sin ruta.
3. **Deploy Blueprint.** Render crea la base `orvian-db` y el servicio `orvian-api`. La primera construcción tarda varios minutos.

Qué hace cada pieza:

- **`render.yaml`** declara la base y el servicio, enlaza host, puerto, nombre, usuario y clave de la base con las variables `ORVIAN_DB_*`, y pide a Render que genere `ORVIAN_JWT_SECRETO` (256 bits en Base64).
- **`Dockerfile`** compila con Maven en una etapa y ejecuta el WAR en otra, con un JRE 17, un usuario sin privilegios y una JVM ajustada para pocos recursos.
- **`.dockerignore`** impide que `application-local.properties` entre a la imagen.
- **`/api/health`** es la ruta pública que Render consulta para saber que la API arrancó.
- **Perfil `prod`** (`application-prod.properties`): arma la dirección de la base con las variables, crea las tablas al arrancar y toma la IP real del cliente desde `X-Forwarded-For`.

Verificación: `https://orvian-api-04ce.onrender.com/api/health` debe responder `{"aplicacion":"Orvian API","estado":"ok"}`, y `/api/tareas` debe responder 401.

## 2. Frontend en Netlify

Archivos involucrados: `netlify.toml` (raíz), `frontend/orvian-web/scripts/generar-entorno-netlify.mjs`, `angular.json` y `package.json`.

1. En Netlify: **Add new site → Import an existing project → GitHub** y elegir el repositorio. Netlify lee `netlify.toml`.
2. Elegir el nombre del sitio.
3. Definir la variable `ORVIAN_API_URL` con la dirección de la API, sin barra final.
4. **Deploy.**

Qué hace cada pieza:

- **`netlify.toml`** indica la carpeta base `frontend/orvian-web`, el comando `npm run build:netlify` y la carpeta de publicación. Define además la regla que devuelve `index.html` en cualquier ruta (por eso recargar `/grupos` no da 404) y las cabeceras de seguridad: HSTS, `X-Content-Type-Options`, `X-Frame-Options`, política de referencia, permisos del navegador y una política de contenido (CSP).
- **`generar-entorno-netlify.mjs`** lee `ORVIAN_API_URL`, comprueba que sea una dirección `https` sin ruta y genera el archivo de entorno. Si falta o es inválida, **detiene la compilación** en lugar de publicar un sitio mal configurado.
- **Configuración `netlify` de `angular.json`**: compilación de producción con base `/` y direcciones limpias.

## 3. Primer administrador

La aplicación no permite asignarse el rol de administrador, y la base de Render nace vacía. Hacemos lo siguiente:

1. Registrar la cuenta desde la pantalla de registro, con una contraseña que cumpla la política.
2. En el panel de Render, abrir **orvian-db → Connections** y copiar los datos de la sección *External*.
3. Conectar pgAdmin: *Register → Server*, con esos datos y **SSL mode = require**. Si la conexión no abre, permitir la IP en **Access Control**.
4. Ejecutar sobre la base `orvian`:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE correo = 'correo@del.administrador';
```

5. Cerrar sesión y volver a entrar: el rol viaja dentro del token, y el anterior se emitió cuando la cuenta era de estudiante.
6. Crear los cursos desde **Administración → Cursos**.
7. Al terminar, cerrar el acceso externo a la base en **Access Control**: la API usa la red interna.

No cargamos `02_usuarios_de_prueba.sql` en producción: sus contraseñas están en un repositorio público.

## 4. Verificación posterior al despliegue

| Prueba | Resultado esperado |
|---|---|
| Abrir la aplicación | Pantalla de acceso con candado de HTTPS |
| Consola del navegador (F12) | Sin errores de CORS ni mensajes `Refused to...` |
| Registrar una cuenta | Entra al Inicio; en *Network* se ven llamadas a `onrender.com` |
| Abrir directamente `/privacidad` y recargar una ruta interna | Se muestra la aplicación, sin 404 |
| `/swagger-ui.html` en la API | No muestra la documentación |
| `/api/tareas` sin sesión | 401 con el JSON de error |
| Entrar como estudiante y escribir `/admin` | Vuelve al Inicio |
| Invitar entre dos cuentas, aceptar y asignar una tarea | Funciona y aparecen los avisos de confirmación |

## 5. Operación

- **Redespliegue.** Cada `git push` a `main` redespliega Render y Netlify. Los cambios de variables en Render también redespliegan la API.
- **API dormida.** En el plan gratuito, Render duerme la API tras 15 minutos sin tráfico y tarda de uno a dos minutos en despertarla. La pantalla de acceso lo detecta a los 4 segundos, lo avisa y despierta la API al abrirse. Antes de una presentación conviene abrir `/api/health` unos 5 minutos antes.
- **Caducidad de la base.** La base gratuita de Render caduca a los 30 días de creada y tiene 14 días de gracia antes de borrarse. Hay que anotar la fecha de creación y respaldar antes.
- **Respaldo.** Con los datos *External* de la base y SSL:

```bash
pg_dump "postgresql://USUARIO:CLAVE@HOST:5432/orvian?sslmode=require" -Fc -f respaldo.dump
```

El archivo contiene datos personales: no se sube a Git.

- **Rotar el secreto de los tokens.** Cambiar `ORVIAN_JWT_SECRETO` invalida todas las sesiones abiertas; las personas tendrán que iniciar sesión de nuevo.
- **Logs.** En Render, **orvian-api → Logs** muestra el arranque (`Started OrvianApiApplication in X seconds`); en Netlify, **Deploys** conserva el registro de cada compilación.

## 6. Solución de problemas

| Síntoma | Causa y solución |
|---|---|
| Error de CORS en la consola | El valor de `ORVIAN_CORS_ORIGENES` no coincide exactamente con la dirección de Netlify: revisar `https`, la barra final y el nombre. Al corregirlo, Render redespliega. |
| El despliegue de Netlify falla con «Falta la variable ORVIAN_API_URL» | Definir la variable en **Site configuration → Environment variables** y usar **Trigger deploy**. |
| Página en blanco o sin estilos y mensajes `Refused to...` | La política de contenido bloquea algo: revisar el mensaje. Como último recurso, quitar la línea `Content-Security-Policy` de `netlify.toml`. |
| La primera petición tarda mucho | La API estaba dormida: esperar uno o dos minutos. |
| Todas las peticiones responden 401 tras cambiar variables | Cambió el secreto de los tokens: iniciar sesión de nuevo. |
| Error de autenticación con la base en el log de Render | Revisar que las variables `ORVIAN_DB_*` sigan enlazadas a `orvian-db` en **Environment**. |
| La base desapareció | Caducó el plan gratuito: recrearla, cargar el respaldo y volver a crear al administrador. |
