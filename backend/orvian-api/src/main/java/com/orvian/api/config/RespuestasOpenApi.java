// Paquete de las clases de configuración
package com.orvian.api.config;

// Colección vacía inmutable
import java.util.Collections;
// Mapa que conserva el orden de inserción
import java.util.LinkedHashMap;
// Interfaz de mapa
import java.util.Map;
// Interfaz de conjunto
import java.util.Set;
// Conjunto que mantiene sus elementos ordenados
import java.util.TreeSet;

// Componentes reutilizables del documento
import io.swagger.v3.oas.models.Components;
// Modelo del documento OpenAPI
import io.swagger.v3.oas.models.OpenAPI;
// Una operación de la API (método y ruta)
import io.swagger.v3.oas.models.Operation;
// Las operaciones de una ruta
import io.swagger.v3.oas.models.PathItem;
// Contenido de una respuesta
import io.swagger.v3.oas.models.media.Content;
// Esquema de un número entero
import io.swagger.v3.oas.models.media.IntegerSchema;
// Tipo de contenido de una respuesta
import io.swagger.v3.oas.models.media.MediaType;
// Esquema de un objeto
import io.swagger.v3.oas.models.media.ObjectSchema;
// Esquema genérico
import io.swagger.v3.oas.models.media.Schema;
// Esquema de un texto
import io.swagger.v3.oas.models.media.StringSchema;
// Una respuesta de la API
import io.swagger.v3.oas.models.responses.ApiResponse;
// Todas las respuestas de una operación
import io.swagger.v3.oas.models.responses.ApiResponses;

// Completa la documentación OpenAPI: códigos 201 y 204, errores de cada operación y resúmenes en español, sin tocar los controladores
public final class RespuestasOpenApi {

    // Nombre del esquema que describe los errores
    private static final String ESQUEMA_ERROR = "Problema";
    // Tipo de contenido con el que Spring devuelve los errores
    private static final String TIPO_ERROR = "application/problem+json";

    // Operaciones públicas: no exigen token
    private static final Set<String> PUBLICAS = Set.of("GET /api/health", "POST /api/auth/registro", "POST /api/auth/login");
    // Operaciones que responden 204 aunque no sean DELETE
    private static final Set<String> SIN_CONTENIDO = Set.of("PUT /api/perfil/contrasena");
    // Operaciones POST que no crean nada y por eso responden 200
    private static final Set<String> NO_CREAN = Set.of("POST /api/auth/login", "POST /api/recursos/{id}/descarga");

    // Operaciones cuyo código de éxito no sigue la regla general (POST es 201 y DELETE es 204)
    private static final Map<String, String> EXITO_ESPECIAL = Map.of(
            "POST /api/grupos/{id}/invitaciones", "202",
            "POST /api/invitaciones/{id}/aceptar", "200",
            "POST /api/invitaciones/{id}/rechazar", "204");

    // Texto de cada código de error
    private static final Map<Integer, String> DESCRIPCIONES = Map.of(
            400, "Datos inválidos o regla de negocio incumplida",
            401, "No autenticado: falta el token, es inválido o venció",
            403, "Sin permiso para esta acción",
            404, "No existe o pertenece a otra persona o grupo",
            409, "Conflicto con datos existentes",
            429, "Demasiados intentos fallidos; revisa la cabecera Retry-After");

    // Datos de una operación: su resumen y los errores propios que puede devolver
    private static final class Ficha {
        // Resumen en español
        private final String resumen;
        // Códigos de error de la operación
        private final int[] errores;

        // Crea la ficha
        private Ficha(String resumen, int[] errores) {
            // Guarda el resumen
            this.resumen = resumen;
            // Guarda los códigos
            this.errores = errores;
        }
    }

    // Atajo para crear una ficha con una lista de errores
    private static Ficha f(String resumen, int... errores) {
        // Crea la ficha
        return new Ficha(resumen, errores);
    }

    // Ficha de cada operación, con la clave «MÉTODO ruta»
    private static final Map<String, Ficha> FICHAS = Map.ofEntries(
            Map.entry("GET /api/health", f("Comprobar que la API está en línea")),
            Map.entry("POST /api/auth/registro", f("Registrar una cuenta de estudiante", 400, 409)),
            Map.entry("POST /api/auth/login", f("Iniciar sesión y obtener el token", 400, 401, 429)),
            Map.entry("GET /api/auth/yo", f("Consultar mi cuenta")),
            Map.entry("PUT /api/perfil", f("Editar mis datos personales", 400)),
            Map.entry("PUT /api/perfil/contrasena", f("Cambiar mi contraseña", 400, 429)),
            Map.entry("GET /api/resumen", f("Ver mi resumen académico")),
            Map.entry("GET /api/cursos", f("Listar los cursos")),
            Map.entry("POST /api/admin/cursos", f("Crear un curso (solo administradores)", 400, 403, 409)),
            Map.entry("GET /api/admin/usuarios", f("Listar usuarios (solo administradores)", 403)),
            Map.entry("GET /api/tareas", f("Listar mis tareas", 400)),
            Map.entry("POST /api/tareas", f("Crear una tarea", 400)),
            Map.entry("GET /api/tareas/{id}", f("Consultar una tarea", 404)),
            Map.entry("PUT /api/tareas/{id}", f("Editar una tarea", 400, 403, 404)),
            Map.entry("PATCH /api/tareas/{id}/avance", f("Registrar el estado y el avance de una tarea", 400, 404)),
            Map.entry("DELETE /api/tareas/{id}", f("Borrar una tarea", 403, 404)),
            Map.entry("GET /api/grupos", f("Listar mis grupos")),
            Map.entry("POST /api/grupos", f("Crear un grupo", 400)),
            Map.entry("GET /api/grupos/{id}", f("Consultar un grupo con sus integrantes", 404)),
            Map.entry("POST /api/grupos/{id}/invitaciones", f("Invitar a una persona por correo (solo el líder)", 400, 403, 404)),
            Map.entry("GET /api/grupos/{id}/invitaciones", f("Listar las invitaciones pendientes del grupo (solo el líder)", 403, 404)),
            Map.entry("DELETE /api/grupos/{id}/invitaciones/{invitacionId}", f("Cancelar una invitación pendiente (solo el líder)", 403, 404)),
            Map.entry("GET /api/invitaciones", f("Ver mis invitaciones pendientes")),
            Map.entry("POST /api/invitaciones/{id}/aceptar", f("Aceptar una invitación y entrar al grupo", 404, 409)),
            Map.entry("POST /api/invitaciones/{id}/rechazar", f("Rechazar una invitación", 404)),
            Map.entry("DELETE /api/grupos/{id}/integrantes/{integranteId}", f("Quitar a un integrante o abandonar el grupo", 400, 403, 404)),
            Map.entry("DELETE /api/grupos/{id}", f("Eliminar un grupo (solo el líder)", 403, 404)),
            Map.entry("GET /api/grupos/{grupoId}/tareas", f("Listar las tareas de un grupo", 400, 404)),
            Map.entry("POST /api/grupos/{grupoId}/tareas", f("Crear una tarea del grupo", 400, 403, 404)),
            Map.entry("PUT /api/grupos/{grupoId}/tareas/{tareaId}", f("Editar una tarea del grupo (solo el líder)", 400, 403, 404)),
            Map.entry("PATCH /api/grupos/{grupoId}/tareas/{tareaId}/avance", f("Registrar el avance de una tarea del grupo", 400, 403, 404)),
            Map.entry("DELETE /api/grupos/{grupoId}/tareas/{tareaId}", f("Borrar una tarea del grupo (solo el líder)", 403, 404)),
            Map.entry("GET /api/recursos", f("Buscar y listar recursos", 400)),
            Map.entry("POST /api/recursos", f("Compartir un recurso", 400, 404)),
            Map.entry("GET /api/recursos/{id}", f("Consultar un recurso", 404)),
            Map.entry("PUT /api/recursos/{id}", f("Editar un recurso (solo el autor)", 400, 403, 404)),
            Map.entry("POST /api/recursos/{id}/descarga", f("Registrar una descarga y obtener el enlace", 404)),
            Map.entry("DELETE /api/recursos/{id}", f("Borrar un recurso", 403, 404)));

    // Clase de utilidades: no se crean objetos
    private RespuestasOpenApi() {
    }

    // Completa el documento OpenAPI que genera springdoc
    public static void aplicar(OpenAPI openApi) {
        // Si el documento no tiene componentes, se crean
        if (openApi.getComponents() == null) {
            // Crea el contenedor de componentes
            openApi.setComponents(new Components());
        }
        // Registra el esquema que describe los errores
        openApi.getComponents().addSchemas(ESQUEMA_ERROR, esquemaDelError());
        // Sin rutas no hay nada más que ajustar
        if (openApi.getPaths() == null) {
            // Termina
            return;
        }
        // Recorre cada ruta y, dentro de ella, cada operación
        openApi.getPaths().forEach((ruta, item) -> item.readOperationsMap().forEach((metodo, operacion) -> ajustar(metodo.name() + " " + ruta, metodo, operacion)));
    }

    // Ajusta una operación: resumen, seguridad y respuestas
    private static void ajustar(String clave, PathItem.HttpMethod metodo, Operation operacion) {
        // Ficha de la operación, si existe
        Ficha ficha = FICHAS.get(clave);
        // Si hay ficha, se pone el resumen en español
        if (ficha != null) {
            // Guarda el resumen
            operacion.setSummary(ficha.resumen);
        }
        // Indica si la operación es pública
        boolean publica = PUBLICAS.contains(clave);
        // Las operaciones públicas no muestran el candado de seguridad
        if (publica) {
            // Una lista vacía anula la seguridad global
            operacion.setSecurity(Collections.emptyList());
        }
        // Respuestas que generó springdoc
        ApiResponses originales = operacion.getResponses() == null ? new ApiResponses() : operacion.getResponses();
        // Nuevas respuestas, en el orden que se mostrará
        ApiResponses ordenadas = new ApiResponses();
        // Respuesta de éxito que generó springdoc, siempre con el código 200
        ApiResponse exito = originales.get("200");
        // Si existe, se le corrige el código
        if (exito != null) {
            // Código de éxito propio de la operación, si no sigue la regla general
            String especial = EXITO_ESPECIAL.get(clave);
            // Las operaciones con código propio se documentan con ese código
            if (especial != null) {
                // Las respuestas 204 no llevan cuerpo
                if ("204".equals(especial)) {
                    // No hay cuerpo en la respuesta
                    exito.setContent(null);
                    // Descripción de la respuesta
                    exito.setDescription("Sin contenido: la operación se realizó");
                } else if ("202".equals(especial)) {
                    // Descripción de la respuesta
                    exito.setDescription("Aceptada: la invitación queda pendiente de respuesta");
                }
                // Se documenta con su código propio
                ordenadas.addApiResponse(especial, exito);
            // Los borrados y el cambio de contraseña no devuelven contenido
            } else if (metodo == PathItem.HttpMethod.DELETE || SIN_CONTENIDO.contains(clave)) {
                // No hay cuerpo en la respuesta
                exito.setContent(null);
                // Descripción de la respuesta
                exito.setDescription("Sin contenido: la operación se realizó");
                // Se documenta como 204
                ordenadas.addApiResponse("204", exito);
            } else if (metodo == PathItem.HttpMethod.POST && !NO_CREAN.contains(clave)) {
                // Descripción de la respuesta
                exito.setDescription("Creado");
                // Las creaciones se documentan como 201
                ordenadas.addApiResponse("201", exito);
            } else {
                // El resto sigue siendo 200
                ordenadas.addApiResponse("200", exito);
            }
        }
        // Códigos de error, ordenados de menor a mayor
        TreeSet<Integer> codigos = new TreeSet<>();
        // Si hay ficha, se agregan sus errores propios
        if (ficha != null) {
            // Recorre los errores de la ficha
            for (int codigo : ficha.errores) {
                // Agrega el código
                codigos.add(codigo);
            }
        }
        // Toda operación protegida puede responder 401
        if (!publica) {
            // Agrega el código 401
            codigos.add(401);
        }
        // Agrega cada respuesta de error
        for (Integer codigo : codigos) {
            // Respuesta de error con el esquema Problema
            ordenadas.addApiResponse(String.valueOf(codigo), respuestaDeError(codigo, clave));
        }
        // Conserva cualquier otra respuesta que ya existiera
        originales.forEach((codigo, respuesta) -> {
            // Solo se agregan las que no se hayan puesto ya
            if (!"200".equals(codigo) && !ordenadas.containsKey(codigo)) {
                // Agrega la respuesta
                ordenadas.addApiResponse(codigo, respuesta);
            }
        });
        // Reemplaza las respuestas de la operación
        operacion.setResponses(ordenadas);
    }

    // Crea una respuesta de error que apunta al esquema Problema
    private static ApiResponse respuestaDeError(int codigo, String clave) {
        // Texto del código
        String texto = DESCRIPCIONES.get(codigo);
        // En el inicio de sesión, el 401 significa credenciales incorrectas
        if (codigo == 401 && "POST /api/auth/login".equals(clave)) {
            // Texto específico del inicio de sesión
            texto = "Correo o contraseña incorrectos";
        }
        // Referencia al esquema Problema
        Schema<?> referencia = new Schema<>().$ref("#/components/schemas/" + ESQUEMA_ERROR);
        // Tipo de contenido con ese esquema
        MediaType tipo = new MediaType().schema(referencia);
        // Respuesta completa
        return new ApiResponse().description(texto).content(new Content().addMediaType(TIPO_ERROR, tipo));
    }

    // Describe el formato ProblemDetail que devuelve la API en los errores
    private static Schema<?> esquemaDelError() {
        // Propiedades del error, en orden
        Map<String, Schema> propiedades = new LinkedHashMap<>();
        // Tipo de problema
        StringSchema tipo = new StringSchema();
        // Ejemplo
        tipo.setExample("about:blank");
        // Registra la propiedad
        propiedades.put("type", tipo);
        // Título del error
        StringSchema titulo = new StringSchema();
        // Ejemplo
        titulo.setExample("Datos inválidos");
        // Registra la propiedad
        propiedades.put("title", titulo);
        // Código HTTP
        IntegerSchema estado = new IntegerSchema();
        // Ejemplo
        estado.setExample(400);
        // Registra la propiedad
        propiedades.put("status", estado);
        // Detalle en español
        StringSchema detalle = new StringSchema();
        // Ejemplo
        detalle.setExample("Hay datos inválidos en la petición");
        // Registra la propiedad
        propiedades.put("detail", detalle);
        // Ruta que originó el error
        StringSchema instancia = new StringSchema();
        // Ejemplo
        instancia.setExample("/api/auth/registro");
        // Registra la propiedad
        propiedades.put("instance", instancia);
        // Mensajes por campo, solo en errores de validación
        ObjectSchema errores = new ObjectSchema();
        // Cada valor es un texto
        errores.setAdditionalProperties(new StringSchema());
        // Descripción de la propiedad
        errores.setDescription("Solo en errores de validación: mensaje de cada campo inválido");
        // Registra la propiedad
        propiedades.put("errores", errores);
        // Objeto que agrupa todas las propiedades
        ObjectSchema esquema = new ObjectSchema();
        // Descripción del esquema
        esquema.setDescription("Error con el formato estándar ProblemDetail");
        // Asigna las propiedades
        esquema.setProperties(propiedades);
        // Devuelve el esquema
        return esquema;
    }
}
