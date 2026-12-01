# Orvian

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F)
![Angular](https://img.shields.io/badge/Angular-21-DD0031)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3)

**Aplicación web de gestión académica y colaboración estudiantil.**
Desarrollamos Orvian como proyecto integral del curso *Soluciones Web y Aplicaciones Distribuidas*: una API REST con Spring Boot y una interfaz de página única con Angular, que permiten a los estudiantes organizar sus tareas, formar grupos de trabajo y compartir recursos de estudio.

## Contenido

1. [Qué problema resolvemos](#qué-problema-resolvemos)
2. [Funcionalidades](#funcionalidades)
3. [Arquitectura](#arquitectura)
4. [Stack tecnológico](#stack-tecnológico)
5. [Estructura del repositorio](#estructura-del-repositorio)
6. [Puesta en marcha local](#puesta-en-marcha-local)
7. [Configuración y variables de entorno](#configuración-y-variables-de-entorno)
8. [API REST](#api-rest)
9. [Seguridad](#seguridad)
10. [Pruebas](#pruebas)
11. [Decisiones de diseño](#decisiones-de-diseño)
12. [Limitaciones conocidas y trabajo futuro](#limitaciones-conocidas-y-trabajo-futuro)
13. [Equipo y licencia](#equipo-y-licencia)

## Qué problema resolvemos

Los estudiantes reparten su trabajo entre listas personales, chats y carpetas compartidas, sin una vista común del avance ni de los materiales. Orvian reúne en un solo lugar tres necesidades: **qué tengo que entregar y cómo voy**, **con quién trabajo y quién hace qué**, y **qué material útil circula entre compañeros**.

## Funcionalidades

| Módulo | Qué permite |
|---|---|
| **Cuentas** | Registro con validación, inicio de sesión con token JWT, edición de datos personales y cambio de contraseña. |
| **Inicio** | Resumen académico: cumplimiento, tareas por hacer, próxima entrega, grupos activos y recursos compartidos. |
| **Mis tareas** | Tablero de tres columnas (pendiente, en progreso, hecha) con arrastrar y soltar, avance porcentual, fecha límite y marca de vencida. |
| **Recursos** | Biblioteca de enlaces de estudio con búsqueda, filtro por tipo, orden por popularidad, Top 10 y contador de descargas. Se comparten de forma pública o solo con un grupo. |
| **Grupos** | Creación de grupos con rol de líder o miembro, tareas compartidas con asignación, e **invitaciones con aceptación**: nadie entra a un grupo sin decidirlo. |
| **Administración** | Listado paginado de usuarios y alta de cursos, solo para administradores. |
| **Privacidad** | Política de privacidad versionada y consentimiento registrado en el alta de la cuenta. |

Detalles de interfaz: diseño oscuro con paleta propia, adaptable a celular (barra inferior), avisos de confirmación, marcadores de carga (*skeletons*), medidor de fortaleza de contraseña y componentes accesibles (etiquetas, regiones `aria-live`, respeto de `prefers-reduced-motion`).

## Arquitectura

Seguimos una arquitectura de tres niveles: un cliente Angular, una API REST sin estado y una base de datos relacional.

```mermaid
flowchart LR
    U["Navegador<br/>Angular 21 (SPA)"] -->|"HTTPS · JSON · Bearer JWT"| A["API REST<br/>Spring Boot 3.5"]
    A -->|"JPA / Hibernate"| D[("PostgreSQL")]
```

Dentro del backend aplicamos separación estricta por capas: ninguna petición salta de controlador a repositorio.

```mermaid
flowchart LR
    P["Petición HTTP"] --> F["Filtros de seguridad<br/>CORS · JWT · roles"]
    F --> C["Controller<br/>DTO de entrada y salida"]
    C --> S["Service<br/>reglas de negocio · @Transactional"]
    S --> R["Repository<br/>Spring Data JPA · JPQL"]
    R --> BD[("PostgreSQL")]
```

**Modelo de datos** (7 tablas):

```mermaid
erDiagram
    USUARIOS ||--o{ TAREAS : "responsable"
    USUARIOS ||--o{ GRUPOS : "crea"
    USUARIOS ||--o{ MEMBRESIAS_GRUPO : "pertenece"
    USUARIOS ||--o{ RECURSOS : "publica"
    USUARIOS ||--o{ INVITACIONES_GRUPO : "envía"
    CURSOS |o--o{ TAREAS : "clasifica"
    CURSOS |o--o{ GRUPOS : "asocia"
    CURSOS |o--o{ RECURSOS : "clasifica"
    GRUPOS ||--o{ MEMBRESIAS_GRUPO : "tiene"
    GRUPOS |o--o{ TAREAS : "contiene"
    GRUPOS |o--o{ RECURSOS : "comparte"
    GRUPOS ||--o{ INVITACIONES_GRUPO : "recibe"
```

Paquetes del backend (`com.orvian.api`):

| Paquete | Responsabilidad |
|---|---|
| `config` | Seguridad, emisión y verificación de JWT, CORS, OpenAPI y errores de seguridad. |
| `controller` | Endpoints REST; reciben y devuelven DTO, sin lógica de negocio. |
| `service` | Reglas de negocio, transacciones, control de acceso a grupos y límite de intentos. |
| `repository` | Spring Data JPA: consultas derivadas y consultas JPQL. |
| `entity` | Entidades JPA y enumeraciones. |
| `dto` | Objetos de entrada con validaciones y de salida sin datos sensibles. |
| `exception` | Excepciones propias y su conversión a respuestas HTTP. |
| `validation`, `util`, `security` | Validación de contraseñas, utilidades compartidas y obtención del usuario del token. |

## Stack tecnológico

**Backend**

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje y plataforma |
| Spring Boot | 3.5.16 | Base de la aplicación |
| Spring Web (MVC) | — | API REST |
| Spring Data JPA + Hibernate | Hibernate 6.6 | Persistencia, repositorios y JPQL |
| Spring Security + OAuth2 Resource Server | — | Autenticación con JWT (HS256) y autorización por roles |
| Bean Validation (Jakarta) | — | Validación de entradas, incluida una restricción propia de contraseña segura |
| springdoc-openapi | 2.8.12 | Documentación OpenAPI y Swagger UI |
| PostgreSQL + controlador JDBC | 18 | Base de datos relacional |
| Maven | 3.9 o superior | Construcción y dependencias |
| JUnit 5, Mockito, AssertJ, spring-security-test | Gestionadas por Spring Boot | Pruebas |

**Frontend**

| Tecnología | Versión | Uso |
|---|---|---|
| Angular | 21 | SPA con componentes independientes, señales y carga diferida de rutas |
| TypeScript | 5.9 | Lenguaje |
| RxJS | 7.8 | Flujos de datos y llamadas HTTP |
| Bootstrap + Bootstrap Icons | 5.3 y 1.13 | Sistema de diseño base e iconografía |
| Vitest + jsdom | 4 y 28 | Pruebas de componentes y servicios |
| Node.js | 22 o superior | Entorno de desarrollo |

**Herramientas:** Visual Studio Code, Git y GitHub, pgAdmin 4, PowerShell (script de verificación de la API).

## Estructura del repositorio

```text
orvian/
├── backend/orvian-api/        API REST (Spring Boot, Maven)
│   ├── src/main/java/...      Código fuente por capas
│   ├── src/main/resources/    application.properties y perfiles
│   └── src/test/java/...      Pruebas del backend
├── frontend/orvian-web/       Aplicación Angular
│   └── src/app/
│       ├── core/              Sesión, interceptores, guardas, modelos y servicios de la API
│       ├── layout/            Menú lateral, barra superior y navegación inferior
│       ├── features/          Una carpeta por pantalla (auth, inicio, tareas, recursos, grupos, perfil, admin, privacidad)
│       └── shared/            Componentes reutilizables (logo, avisos, esqueletos, medidor de contraseña)
├── base_datos/                Scripts SQL de creación de la base y de usuarios de prueba
├── docs/                      Guía de instalación para cada integrante
├── scripts/                   Preparación del entorno local (configuración y secretos)
├── probar_api.ps1             Verificación de la API de punta a punta
├── configurar_produccion.ps1  Variables de entorno del perfil de producción
└── README.md
```

## Puesta en marcha local

Requisitos: **JDK 17**, **Maven 3.9+**, **Node.js 22+**, **PostgreSQL** (con pgAdmin) y **Git**. La guía paso a paso, con la configuración de Java y Maven en Windows y la solución de problemas frecuentes, está en [`docs/GUIA_INSTALACION.md`](docs/GUIA_INSTALACION.md). El resumen:

```bash
# 1. Clonar el repositorio
git clone <url-del-repositorio>
cd orvian

# 2. Base de datos: ejecutar base_datos/01_crear_base.sql en pgAdmin
#    (crea el usuario orvian_app y la base orvian; cada instrucción por separado)

# 3. Configuración local con secretos propios (no se sube a Git)
powershell -ExecutionPolicy Bypass -File scripts\preparar_entorno_local.ps1

# 4. Backend en http://localhost:8080 (Hibernate crea las tablas al arrancar)
cd backend/orvian-api
mvn clean test
mvn spring-boot:run

# 5. Cuentas de prueba: ejecutar base_datos/02_usuarios_de_prueba.sql en pgAdmin

# 6. Frontend en http://localhost:4200
cd ../../frontend/orvian-web
npm install
npm start
```

Las cuentas de prueba (una administradora y un estudiante) están descritas en la guía de instalación. Son **solo para desarrollo** y no deben usarse en un entorno público.

## Configuración y variables de entorno

Ningún secreto vive en el repositorio. En local se guardan en `application-local.properties` (ignorado por Git, con plantilla `application-local.properties.ejemplo`); en producción llegan por variables de entorno.

| Variable | Dónde se usa | Descripción |
|---|---|---|
| `ORVIAN_DB_URL` | Perfil `prod` | Cadena JDBC de PostgreSQL |
| `ORVIAN_DB_USUARIO` | Perfil `prod` | Usuario de la base de datos |
| `ORVIAN_DB_CLAVE` | Perfil `prod` | Contraseña de la base de datos |
| `ORVIAN_JWT_SECRETO` | Perfil `prod` | Secreto para firmar los tokens; mínimo 256 bits |
| `ORVIAN_CORS_ORIGENES` | Perfil `prod` | Orígenes del frontend autorizados, separados por comas |

Principio que seguimos: **lo que cambia entre entornos no se escribe en el código**. La dirección de la API, los orígenes CORS, la base de datos y los secretos se resuelven por configuración.

## API REST

Todas las rutas, salvo las marcadas como públicas, exigen `Authorization: Bearer <token>`. Los listados aceptan `pagina` y `tamano` (máximo 50) y responden `{ content, page }`. Con el backend en desarrollo, la documentación interactiva está en `http://localhost:8080/swagger-ui.html`; en producción Swagger permanece desactivado.

| Área | Endpoints |
|---|---|
| Autenticación | `POST /api/auth/registro` (público), `POST /api/auth/login` (público), `GET /api/auth/yo` |
| Cuenta | `PUT /api/perfil`, `PUT /api/perfil/contrasena`, `GET /api/resumen` |
| Cursos y administración | `GET /api/cursos`, `POST /api/admin/cursos` (ADMIN), `GET /api/admin/usuarios` (ADMIN) |
| Tareas | `GET` y `POST /api/tareas`; `GET`, `PUT` y `DELETE /api/tareas/{id}`; `PATCH /api/tareas/{id}/avance` |
| Grupos | `GET` y `POST /api/grupos`; `GET` y `DELETE /api/grupos/{id}`; `DELETE /api/grupos/{id}/integrantes/{integranteId}` |
| Invitaciones | `POST`, `GET` `/api/grupos/{id}/invitaciones`; `DELETE /api/grupos/{id}/invitaciones/{invitacionId}`; `GET /api/invitaciones`; `POST /api/invitaciones/{id}/aceptar` y `/rechazar` |
| Tareas de grupo | `GET` y `POST /api/grupos/{grupoId}/tareas`; `PUT` y `DELETE .../{tareaId}`; `PATCH .../{tareaId}/avance` |
| Recursos | `GET` y `POST /api/recursos`; `GET`, `PUT` y `DELETE /api/recursos/{id}`; `POST /api/recursos/{id}/descarga` |
| Estado | `GET /api/health` (público) |

**Errores.** Todos los errores usan el formato estándar `ProblemDetail`, con un objeto `errores` por campo en las validaciones. Los códigos que emitimos son 400, 401, 403, 404, 405, 409 y 429, y la documentación OpenAPI los declara en cada operación (201 en las creaciones, 202 al invitar, 204 en los borrados).

## Seguridad

- **Autenticación.** Tokens JWT firmados con HS256, de 2 horas de vigencia, emitidos por nuestra API y verificados con Spring Security. El rol viaja en el token y se aplica en cada petición.
- **Contraseñas.** Se almacenan con BCrypt. Rechazamos las comunes, sus variantes con símbolos (`P@ssw0rd`), las repetidas y secuenciales, y las que contienen el nombre o el correo. El formulario muestra además un medidor de fortaleza.
- **Fuerza bruta.** Límite de 5 intentos fallidos por cuenta y dirección IP, y de 50 por dirección, en ventanas de 15 minutos (respuesta 429 con `Retry-After`). El inicio de sesión responde igual ante un correo inexistente que ante una contraseña incorrecta, y compara contra un hash falso para igualar los tiempos.
- **Aislamiento de datos.** Toda consulta de datos personales incluye al dueño o al grupo; un recurso ajeno responde 404, como si no existiera.
- **Privacidad.** Política versionada y consentimiento obligatorio al registrarse, con constancia de versión y momento. Las invitaciones a grupos requieren aceptación y su respuesta es idéntica exista o no la cuenta, para no revelar qué correos están registrados. El detalle de un grupo no expone correos.
- **Entradas.** Validación en el servidor con Bean Validation, y enlaces de recursos restringidos a `http` y `https`. CORS con lista explícita de orígenes, sin comodín.
- **Secretos.** Fuera del código y del repositorio; el artefacto de producción excluye el archivo de configuración local.

## Pruebas

| Capa | Herramienta | Cantidad | Qué cubre |
|---|---|---|---|
| Backend | JUnit 5, Mockito, AssertJ, MockMvc | 168 | Reglas de negocio, capa web, seguridad (401, 403, 400, 409, 429), validaciones y documentación OpenAPI |
| Frontend | Vitest + jsdom | 132 | Servicios, guardas, interceptores, validadores y todas las pantallas |
| API en ejecución | `probar_api.ps1` | 155 verificaciones | Flujos completos: autenticación, permisos por rol, acceso a datos ajenos, invitaciones, recursos y límites |

```bash
cd backend/orvian-api && mvn clean test
cd frontend/orvian-web && npm test -- --watch=false
powershell -ExecutionPolicy Bypass -File probar_api.ps1     # con la API corriendo
```

## Decisiones de diseño

- **Spring Boot 3.5 y no 4.x.** La línea 4 se apoya en Spring Framework 7, que exige Servlet 6.1 (Tomcat 11); optamos por 3.5 por compatibilidad con Java 17 y Tomcat 10.1.
- **JWT sin estado.** La interfaz es una aplicación separada de la API; un token firmado evita sesiones en el servidor y facilita escalar horizontalmente.
- **Solo REST.** Descartamos SOAP por requerimiento del curso; el JSON lo consume Angular de forma natural.
- **Recursos como enlaces, no archivos.** Evitamos almacenar binarios en la base de datos y el consumo de espacio asociado.
- **Reglas en el servidor, ayudas en el cliente.** El frontend valida y orienta (medidor, guardas de rutas), pero toda regla se aplica en la API; las guardas del cliente no sustituyen la autorización.
- **Direcciones con `#` en el empaquetado para Tomcat.** Evitan el error 404 al recargar sin depender de la configuración del servidor.

## Limitaciones conocidas y trabajo futuro

Las dejamos por escrito porque forman parte del estado real del proyecto:

- Los tokens no se pueden revocar antes de vencer (2 horas); invalidar sesiones al cambiar la contraseña queda pendiente.
- No existe recuperación de contraseña por correo ni verificación de que el correo pertenezca a quien se registra.
- Las tablas las crea Hibernate (`ddl-auto`); conviene migrar a migraciones versionadas con Flyway.
- El contador de intentos fallidos vive en memoria de una sola instancia.
- No hay registro de auditoría de las acciones de administración.
- Spring Boot 3.5.x dejó de recibir actualizaciones gratuitas el 30 de junio de 2026; el plan es migrar a la línea 4 cuando el servidor lo permita.
- La eliminación de una cuenta, que la política de privacidad contempla, hoy se atiende manualmente.

## Equipo y licencia

| Integrante | Rol |
|---|---|
| _[DIAZ MONTOYA, ROYER JAVIER]_ | _[Spring Security, JWT & Deploy]_ |
| _[GARCÍA JANAMPA, CARLOS RAÚL]_ | _[Spring Boot & PostgreSQL]_ |
| _[HUERTA CHACHAPOYAS, LUIS JEAMPIERRE]_ | _[Angular 21 & UX]_ |
| _[ACHARTE CHAMPI, WALTER JESUS]_ | _[QA & Testing]_ |
| _[OSCCO ARANGO, ROBERT ALEXANDER]_ | _[Tech Lead & OpenAPI]_ |

Proyecto académico del curso *Soluciones Web y Aplicaciones Distribuidas*. Para colaborar: una rama por tarea (`feature/<nombre>`), `mvn clean test` y `npm test -- --watch=false` en verde antes de subir cambios, y nunca subir `application-local.properties`, contraseñas ni capturas con datos sensibles.
