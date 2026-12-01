-- PASO 1 de la base de datos. Ejecuta CADA instrucción por separado en pgAdmin:
-- selecciona una instrucción y pulsa F5 (CREATE DATABASE no puede correr dentro de un bloque de varias instrucciones).
-- Conéctate a la base "postgres" con el usuario administrador que creaste al instalar PostgreSQL.

-- 1) Usuario de la aplicación. Cambia CAMBIAR_CLAVE por una contraseña tuya (sin comillas simples ni \ dentro).
CREATE ROLE orvian_app LOGIN PASSWORD 'CAMBIAR_CLAVE';

-- 2) Base de datos de Orvian con ese usuario como dueño.
CREATE DATABASE orvian OWNER orvian_app;
