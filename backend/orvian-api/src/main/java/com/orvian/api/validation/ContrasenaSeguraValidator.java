// Paquete de las validaciones propias
package com.orvian.api.validation;

// Utilidad que decide si una contraseña es fácil de adivinar
import com.orvian.api.util.ContrasenasComunes;

// Contexto de la validación
import jakarta.validation.ConstraintValidator;
// Contexto de la validación
import jakarta.validation.ConstraintValidatorContext;

// Aplica la regla de contraseña segura a un texto
public class ContrasenaSeguraValidator implements ConstraintValidator<ContrasenaSegura, String> {

    // Devuelve verdadero si la contraseña es aceptable
    @Override
    public boolean isValid(String contrasena, ConstraintValidatorContext contexto) {
        // Si está vacía, de eso se encargan @NotBlank y @Size
        if (contrasena == null) {
            // No hay nada que rechazar aquí
            return true;
        }
        // Es válida si no es una contraseña débil
        return !ContrasenasComunes.esDebil(contrasena);
    }
}
