// Paquete de las pruebas de configuración
package com.orvian.api.config;

// Verificaciones legibles de AssertJ
import static org.assertj.core.api.Assertions.assertThat;

// Anotación que marca un método como prueba
import org.junit.jupiter.api.Test;

// Modelo del documento OpenAPI
import io.swagger.v3.oas.models.OpenAPI;
// Una operación de la API
import io.swagger.v3.oas.models.Operation;
// Las operaciones de una ruta
import io.swagger.v3.oas.models.PathItem;
// Colección de rutas
import io.swagger.v3.oas.models.Paths;
// Contenido de una respuesta
import io.swagger.v3.oas.models.media.Content;
// Tipo de contenido de una respuesta
import io.swagger.v3.oas.models.media.MediaType;
// Una respuesta de la API
import io.swagger.v3.oas.models.responses.ApiResponse;
// Todas las respuestas de una operación
import io.swagger.v3.oas.models.responses.ApiResponses;

// Pruebas de la personalización del documento OpenAPI, sin levantar Spring ni la base de datos
class RespuestasOpenApiTest {

    // Construye un documento con una sola operación que responde 200, como lo genera springdoc
    private OpenAPI documento(String ruta, PathItem.HttpMethod metodo) {
        // Respuesta 200 con contenido
        ApiResponse ok = new ApiResponse().description("OK").content(new Content().addMediaType("*/*", new MediaType()));
        // Operación con esa respuesta
        Operation operacion = new Operation().responses(new ApiResponses().addApiResponse("200", ok));
        // Ruta con la operación
        PathItem item = new PathItem();
        // Asocia el método con la operación
        item.operation(metodo, operacion);
        // Documento con esa ruta
        return new OpenAPI().paths(new Paths().addPathItem(ruta, item));
    }

    // Aplica la personalización y devuelve la operación resultante
    private Operation resultado(String ruta, PathItem.HttpMethod metodo) {
        // Documento de prueba
        OpenAPI openApi = documento(ruta, metodo);
        // Aplica la personalización
        RespuestasOpenApi.aplicar(openApi);
        // Devuelve la operación ya ajustada
        return openApi.getPaths().get(ruta).readOperationsMap().get(metodo);
    }

    // Marca el método como prueba
    @Test
    // Las creaciones deben documentarse con 201 y no con 200
    void lasCreacionesDocumentan201() {
        // Operación de crear una tarea
        Operation operacion = resultado("/api/tareas", PathItem.HttpMethod.POST);

        // Responde 201 y no 200
        assertThat(operacion.getResponses()).containsKey("201").doesNotContainKey("200");
        // Conserva el contenido de la respuesta
        assertThat(operacion.getResponses().get("201").getContent()).isNotNull();
        // Documenta los errores de validación y de sesión
        assertThat(operacion.getResponses()).containsKeys("400", "401");
        // Tiene un resumen en español
        assertThat(operacion.getSummary()).isEqualTo("Crear una tarea");
    }

    // Marca el método como prueba
    @Test
    // El inicio de sesión es un POST que no crea nada, así que sigue en 200 y no pide token
    void elLoginSigueEn200YEsPublico() {
        // Operación de iniciar sesión
        Operation operacion = resultado("/api/auth/login", PathItem.HttpMethod.POST);

        // Responde 200 y no 201
        assertThat(operacion.getResponses()).containsKey("200").doesNotContainKey("201");
        // Documenta validación, credenciales incorrectas y exceso de intentos
        assertThat(operacion.getResponses()).containsKeys("400", "401", "429");
        // El 401 del login significa credenciales incorrectas
        assertThat(operacion.getResponses().get("401").getDescription()).isEqualTo("Correo o contraseña incorrectos");
        // No muestra el candado de seguridad
        assertThat(operacion.getSecurity()).isEmpty();
    }

    // Marca el método como prueba
    @Test
    // Los borrados deben documentarse con 204 y sin contenido
    void losBorradosDocumentan204SinContenido() {
        // Operación de borrar una tarea
        Operation operacion = resultado("/api/tareas/{id}", PathItem.HttpMethod.DELETE);

        // Responde 204 y no 200
        assertThat(operacion.getResponses()).containsKey("204").doesNotContainKey("200");
        // No tiene cuerpo
        assertThat(operacion.getResponses().get("204").getContent()).isNull();
        // Documenta permisos, inexistencia y sesión
        assertThat(operacion.getResponses()).containsKeys("401", "403", "404");
        // No documenta errores de validación porque no recibe cuerpo
        assertThat(operacion.getResponses()).doesNotContainKey("400");
    }

    // Marca el método como prueba
    @Test
    // El cambio de contraseña es un PUT sin contenido
    void elCambioDeContrasenaDocumenta204() {
        // Operación de cambiar la contraseña
        Operation operacion = resultado("/api/perfil/contrasena", PathItem.HttpMethod.PUT);

        // Responde 204
        assertThat(operacion.getResponses()).containsKey("204").doesNotContainKey("200");
        // Documenta contraseña incorrecta y exceso de intentos
        assertThat(operacion.getResponses()).containsKeys("400", "429");
    }

    // Marca el método como prueba
    @Test
    // Una consulta protegida solo agrega el 401 y conserva su 200
    void lasConsultasProtegidasDocumentan401() {
        // Operación de ver el resumen
        Operation operacion = resultado("/api/resumen", PathItem.HttpMethod.GET);

        // Sigue respondiendo 200
        assertThat(operacion.getResponses()).containsKey("200");
        // Documenta que puede responder 401
        assertThat(operacion.getResponses()).containsKey("401");
        // Mantiene el candado de seguridad global
        assertThat(operacion.getSecurity()).isNull();
    }

    // Marca el método como prueba
    @Test
    // Las rutas públicas no piden token ni documentan 401
    void lasRutasPublicasNoPidenToken() {
        // Operación de comprobar la salud de la API
        Operation operacion = resultado("/api/health", PathItem.HttpMethod.GET);

        // No muestra el candado de seguridad
        assertThat(operacion.getSecurity()).isEmpty();
        // No documenta 401
        assertThat(operacion.getResponses()).doesNotContainKey("401");
    }

    // Marca el método como prueba
    @Test
    // Las operaciones de administración documentan el 403
    void laAdministracionDocumenta403() {
        // Operación de listar usuarios
        Operation operacion = resultado("/api/admin/usuarios", PathItem.HttpMethod.GET);

        // Documenta sesión y permisos
        assertThat(operacion.getResponses()).containsKeys("401", "403");
    }

    // Marca el método como prueba
    @Test
    // Los errores deben apuntar a un esquema que describe el formato ProblemDetail
    void losErroresUsanElEsquemaProblema() {
        // Documento de prueba con un GET por identificador
        OpenAPI openApi = documento("/api/tareas/{id}", PathItem.HttpMethod.GET);
        // Aplica la personalización
        RespuestasOpenApi.aplicar(openApi);
        // Respuesta 404 de la operación
        ApiResponse noEncontrado = openApi.getPaths().get("/api/tareas/{id}").readOperationsMap().get(PathItem.HttpMethod.GET).getResponses().get("404");

        // Usa el tipo de contenido de los errores de Spring
        assertThat(noEncontrado.getContent()).containsKey("application/problem+json");
        // Apunta al esquema Problema
        assertThat(noEncontrado.getContent().get("application/problem+json").getSchema().get$ref()).isEqualTo("#/components/schemas/Problema");
        // El esquema existe en los componentes
        assertThat(openApi.getComponents().getSchemas()).containsKey("Problema");
        // Y describe los campos del error
        assertThat(openApi.getComponents().getSchemas().get("Problema").getProperties()).containsKeys("type", "title", "status", "detail", "instance", "errores");
    }

    // Marca el método como prueba
    @Test
    // Una operación que no está en la tabla igual recibe los códigos generales
    void unaOperacionNuevaRecibeLosCodigosGenerales() {
        // Operación inventada que no está en la tabla de fichas
        Operation operacion = resultado("/api/nueva", PathItem.HttpMethod.POST);

        // Se documenta como creación
        assertThat(operacion.getResponses()).containsKey("201");
        // Y como operación protegida
        assertThat(operacion.getResponses()).containsKey("401");
    }

    // Marca el método como prueba
    @Test
    // Invitar responde 202 porque la invitación queda pendiente de respuesta
    void invitarDocumenta202() {
        // Operación de invitar a una persona
        Operation operacion = resultado("/api/grupos/{id}/invitaciones", PathItem.HttpMethod.POST);

        // Responde 202 y no 201 ni 200
        assertThat(operacion.getResponses()).containsKey("202").doesNotContainKey("201").doesNotContainKey("200");
        // Documenta validación, permisos e inexistencia
        assertThat(operacion.getResponses()).containsKeys("400", "403", "404");
    }

    // Marca el método como prueba
    @Test
    // Aceptar una invitación devuelve el grupo con 200 aunque sea un POST
    void aceptarDocumenta200() {
        // Operación de aceptar
        Operation operacion = resultado("/api/invitaciones/{id}/aceptar", PathItem.HttpMethod.POST);

        // Responde 200 y conserva su contenido
        assertThat(operacion.getResponses()).containsKey("200").doesNotContainKey("201");
        assertThat(operacion.getResponses().get("200").getContent()).isNotNull();
        // Documenta inexistencia y conflicto
        assertThat(operacion.getResponses()).containsKeys("404", "409");
    }

    // Marca el método como prueba
    @Test
    // Rechazar una invitación responde 204 sin contenido aunque sea un POST
    void rechazarDocumenta204() {
        // Operación de rechazar
        Operation operacion = resultado("/api/invitaciones/{id}/rechazar", PathItem.HttpMethod.POST);

        // Responde 204 y no tiene cuerpo
        assertThat(operacion.getResponses()).containsKey("204").doesNotContainKey("200").doesNotContainKey("201");
        assertThat(operacion.getResponses().get("204").getContent()).isNull();
    }
}
