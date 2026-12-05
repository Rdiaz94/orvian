# Guía de instalación de Orvian (para cada integrante)

Tiempo estimado: 45 a 60 minutos la primera vez. Trabaja en una carpeta **sin espacios ni tildes**, por ejemplo `C:\Proyectos\orvian`.

## 1. Programas que debes instalar

| Programa | Versión | Cómo comprobar |
|---|---|---|
| Git | cualquiera reciente | `git --version` |
| JDK | **17** (Temurin u Oracle) | `java -version` debe decir 17 |
| Maven | 3.9 o superior | `mvn -v` debe mostrar Java 17 |
| Node.js | 22 LTS (mínimo 20.19) | `node -v` |
| PostgreSQL con pgAdmin 4 | 16, 17 o 18, puerto 5432 | pgAdmin abre y conecta |
| Visual Studio Code | reciente | con las extensiones Extension Pack for Java, Spring Boot Extension Pack y Angular Language Service |

Notas: configura la variable `JAVA_HOME` apuntando al JDK 17 y agrega las carpetas `bin` de Java y de Maven al `PATH`. Si tienes varias versiones de Java, `mvn -v` debe mostrar la 17. Anota la contraseña del usuario administrador `postgres` que eliges al instalar PostgreSQL.

## 2. Descargar el proyecto

```
cd C:\Proyectos
git clone https://github.com/USUARIO/orvian.git
cd orvian
git checkout -b feature/mi-primera-tarea
```

(La dirección exacta te la da quien creó el repositorio.)

## 3. Crear la base de datos

1. Abre pgAdmin y conéctate al servidor con el usuario `postgres`.
2. Abre `base_datos/01_crear_base.sql`, cambia `CAMBIAR_CLAVE` por **una contraseña tuya** y ejecuta **cada instrucción por separado** (selecciónala y pulsa F5).
3. Recuerda esa contraseña: la usarás en el paso siguiente.

## 4. Crear tu configuración local (secretos)

```
powershell -ExecutionPolicy Bypass -File scripts\preparar_entorno_local.ps1
```

Te pide la contraseña del paso 3 y genera `application-local.properties` con un secreto propio. **Ese archivo es privado: nunca se sube a Git.**

## 5. Arrancar el backend

```
cd backend\orvian-api
mvn clean test
mvn spring-boot:run
```

- `mvn clean test` debe terminar con `BUILD SUCCESS` (todas las pruebas en verde).
- El backend queda en `http://localhost:8080`. Comprueba `http://localhost:8080/api/health`.
- En el primer arranque Hibernate **crea las tablas solo**. Déjalo corriendo.

## 6. Crear las cuentas de prueba

En pgAdmin, abre Query Tool sobre la base `orvian`, pega el contenido de `base_datos/02_usuarios_de_prueba.sql` y ejecútalo. Quedan:

| Correo | Contraseña | Rol |
|---|---|---|
| ana@correo.com | Clave-123456 | Administrador |
| luis@correo.com | Clave-654321 | Estudiante |

Son cuentas **solo para desarrollo**. Para tu propio administrador: regístrate en la pantalla y ejecuta
`UPDATE usuarios SET rol = 'ADMIN' WHERE correo = 'tu.correo@uni.pe';`

## 7. Arrancar el frontend

En otra terminal:

```
cd frontend\orvian-web
npm install
npm test -- --watch=false
npm start
```

Si `npm install` falla por dependencias, usa `npm install --legacy-peer-deps`. Abre `http://localhost:4200` e inicia sesión con una cuenta de prueba.

## 8. Prueba completa de la API (opcional)

Con el backend corriendo:

```
powershell -ExecutionPolicy Bypass -File probar_api.ps1
```

Debe terminar con `138 correctas, 0 fallidas`. Si lo repites muchas veces seguidas aparece el límite de intentos de inicio de sesión (429): espera 15 minutos o reinicia el backend.

## 9. Documentación de la API

Con el backend corriendo: `http://localhost:8080/swagger-ui.html`.

## Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| `password authentication failed for user "orvian_app"` | La contraseña del paso 4 no es la del paso 3. Borra `application-local.properties` y repite el paso 4 |
| `Falta el secreto JWT` al arrancar | No existe `application-local.properties`: repite el paso 4 |
| `Port 8080 was already in use` | Otro programa usa el puerto 8080 (por ejemplo Tomcat): ciérralo |
| `release version 17 not supported` | Maven usa otro JDK: revisa `JAVA_HOME` y `mvn -v` |
| El login del frontend dice "No se pudo conectar" | El backend no está corriendo |
| Aparecen cientos de advertencias amarillas en VS Code | Son del analizador de nulos, no son errores |

## Reglas de trabajo

1. Crea una rama por tarea y sube con `git push -u origin feature/nombre`.
2. Antes de subir: `mvn clean test` y `npm test -- --watch=false` en verde.
3. Antes de `git add`, revisa `git status`: nunca deben aparecer `application-local.properties`, `node_modules`, `target`, contraseñas ni capturas.
4. Cada persona tiene su **propia** base de datos local: lo que hagas en la tuya no afecta a las demás.
