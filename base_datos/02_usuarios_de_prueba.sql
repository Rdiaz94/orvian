-- PASO 2 de la base de datos. Ejecútalo DESPUÉS de arrancar el backend una vez (así Hibernate crea las tablas).
-- Abre Query Tool sobre la base "orvian", pega todo y pulsa F5.
-- SOLO PARA DESARROLLO: son cuentas de prueba con contraseñas conocidas; nunca las uses en un servidor real.
--   ana@correo.com   / Clave-123456  (ADMIN)
--   luis@correo.com  / Clave-654321  (ESTUDIANTE)
-- Las contraseñas se guardan cifradas con BCrypt, igual que lo hace la aplicación.
INSERT INTO usuarios (nombre, correo, contrasena_hash, rol, carrera, ciclo, fecha_registro)
VALUES
    ('Ana Perez', 'ana@correo.com', '$2a$10$9BZvxGDxb9YiuDlAQhjEf.1qPsFmYWMXccPjsy.4Z9I.VYufjKpp.', 'ADMIN', 'Ingenieria de Sistemas Computacionales', 5, now()),
    ('Luis Rojas', 'luis@correo.com', '$2a$10$4TFL9HP9DwDF0MNFKCoqHOEaDsM5qnbwMR.iz9Ckb3MlbgqhK4LPW', 'ESTUDIANTE', 'Ingenieria de Sistemas Computacionales', 4, now())
ON CONFLICT (correo) DO NOTHING;

-- Verificación: deben aparecer las dos cuentas
SELECT id, nombre, correo, rol FROM usuarios ORDER BY id;

-- Para convertir tu propia cuenta (ya registrada desde la pantalla) en administrador:
-- UPDATE usuarios SET rol = 'ADMIN' WHERE correo = 'tu.correo@uni.pe';
