// Paquete de las validaciones propias
package com.orvian.api.validation;

// Marca la anotación como parte de la documentación
import java.lang.annotation.Documented;
// Lugares donde se puede usar la anotación
import java.lang.annotation.ElementType;
// Hasta cuándo existe la anotación
import java.lang.annotation.Retention;
// Política de retención
import java.lang.annotation.RetentionPolicy;
// Define dónde se puede aplicar
import java.lang.annotation.Target;

// Indica que la anotación es una restricción de validación
import jakarta.validation.Constraint;
// Datos adicionales que exige toda restricción
import jakarta.validation.Payload;

// Rechaza contraseñas fáciles de adivinar: comunes, repetidas, secuenciales o variantes de las anteriores
@Documented
// La lógica está en el validador
@Constraint(validatedBy = ContrasenaSeguraValidator.class)
// Se puede poner en campos, componentes de record y parámetros
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
// Se conserva en tiempo de ejecución para que Spring pueda validar
@Retention(RetentionPolicy.RUNTIME)
public @interface ContrasenaSegura {

    // Mensaje que se devuelve cuando la contraseña es débil
    String message() default "La contraseña es demasiado común o predecible";

    // Grupos de validación, requeridos por el estándar
    Class<?>[] groups() default {};

    // Datos adicionales, requeridos por el estándar
    Class<? extends Payload>[] payload() default {};
}
