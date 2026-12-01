# Guía de instalación de Orvian

Esta guía resume lo necesario para ejecutar Orvian en tu computadora. Tiempo estimado: 30 a 45 minutos la primera vez. Para el contexto del proyecto, consulta el [README](../README.md).

> Trabaja en una carpeta **sin espacios ni tildes**, por ejemplo `C:\Proyectos\orvian`.

## 1. Requisitos

| Programa | Versión | Cómo comprobarlo |
|---|---|---|
| Git | Cualquiera reciente | `git --version` |
| JDK | **17** | `java -version` |
| Maven | 3.9 o superior | `mvn -v` (debe mostrar Java 17) |
| Node.js | 22 LTS o superior | `node -v` |
| PostgreSQL + pgAdmin 4 | 16, 17 o 18 (puerto 5432) | Abrir pgAdmin y conectar |

En Windows, si no tienes `JAVA_HOME` ni Maven en el `PATH`, usa los scripts `scripts\configurar_java17.bat` y `scripts\configurar_maven.bat` (clic derecho, **Ejecutar como administrador**). No instalan nada: solo configuran las variables. Después, cierra y vuelve a abrir las terminales y VS Code.

## 2. Clonar el repositorio

```bash
git clone <https://github.com/Rdiaz94/orvian>
cd orvian
```

## 3. Crear la base de datos

1. En pgAdmin, conéctate con el usuario `postgres` y abre una **Query Tool** sobre la base `postgres`.
2. Abre `base_datos/01_crear_base.sql`, cambia `CAMBIAR_CLAVE` por una contraseña tuya y ejecuta **cada instrucción por separado** (selecciónala y pulsa F5).
3. Esto crea el usuario `orvian_app` y la base `orvian`. Recuerda la contraseña: la pide el paso siguiente.

## 4. Configuración local (secretos)

```bash
powershell -ExecutionPolicy Bypass -File scripts\preparar_entorno_local.ps1
```

Te pide la contraseña del paso 3 y genera `backend/orvian-api/src/main/resources/application-local.properties`, con un secreto de tokens propio. **Ese archivo es privado: nunca se sube a Git** (ya está en `.gitignore`).

## 5. Arrancar el backend

```bash
cd backend/orvian-api
mvn clean test
mvn spring-boot:run
```

- `mvn clean test` debe terminar en `BUILD SUCCESS` (**168 pruebas**).
- La API queda en `http://localhost:8080`. Comprueba `http://localhost:8080/api/health`.
- En el primer arranque, Hibernate **crea las 7 tablas solo**. Deja la terminal abierta.
- Documentación interactiva (solo en desarrollo): `http://localhost:8080/swagger-ui.html`.

## 6. Crear las cuentas de prueba

Con el backend ya arrancado una vez, abre en pgAdmin una **Query Tool sobre la base `orvian`**, pega el contenido de `base_datos/02_usuarios_de_prueba.sql` y ejecútalo.

| Correo | Contraseña | Rol |
|---|---|---|
| `ana@correo.com` | `Clave-123456` | Administradora |
| `luis@correo.com` | `Clave-654321` | Estudiante |

Son cuentas **solo para desarrollo**. Para volver administradora una cuenta propia (registrada desde la pantalla), ejecuta:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE correo = 'tu.correo@uni.pe';
```

## 7. Arrancar el frontend

En otra terminal:

```bash
cd frontend/orvian-web
npm install
npm test -- --watch=false
npm start
```

- Si `npm install` falla por dependencias, usa `npm install --legacy-peer-deps`.
- `npm test` debe dar **132 pruebas**.
- Abre `http://localhost:4200` e inicia sesión con una cuenta de prueba.

## 8. Comprobar que todo funciona

Prueba rápida en pantalla, con dos ventanas del navegador (una normal para Ana y otra de incógnito para Luis):

1. Ana crea un grupo e **invita** a `luis@correo.com`.
2. Luis ve una insignia en **Grupos**, abre la bandeja y **acepta** la invitación.
3. Ana crea una tarea del grupo y se la asigna a Luis.

Verificación completa de la API (con el backend corriendo):

```bash
powershell -ExecutionPolicy Bypass -File probar_api.ps1
```

Debe terminar con **155 correctas, 0 fallidas**. Si la repites muchas veces seguidas aparece el límite de intentos de inicio de sesión (429): espera 15 minutos o reinicia el backend.

## Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| `password authentication failed for user "orvian_app"` | La contraseña del paso 4 no es la del paso 3. Borra `application-local.properties` y repite el paso 4. |
| El backend no arranca y menciona el secreto JWT | Falta `application-local.properties`: repite el paso 4. |
| `Port 8080 was already in use` | Otro programa usa el puerto 8080: ciérralo. |
| `release version 17 not supported` | Maven usa otro JDK: revisa `JAVA_HOME` y `mvn -v`. |
| El login dice que no se pudo conectar | El backend no está corriendo. |
| Al registrarte: «contraseña demasiado común» | Es la política de contraseñas: usa una más larga y menos predecible. |
| Al registrarte no deja continuar | Marca la casilla de la política de privacidad. |
| Cientos de advertencias amarillas en VS Code | Son del analizador de nulos de Java y no son errores. Agrega `"java.compile.nullAnalysis.mode": "disabled"` a la configuración del espacio de trabajo. |

## Reglas para colaborar

1. Una rama por tarea: `git checkout -b feature/nombre-de-la-tarea`.
2. Antes de subir cambios, `mvn clean test` y `npm test -- --watch=false` deben pasar.
3. Revisa `git status` antes de `git add`: nunca deben aparecer `application-local.properties`, `node_modules`, `target`, contraseñas ni capturas con datos sensibles.
4. Cada integrante usa su **propia** base de datos local.
