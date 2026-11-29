// Paquete de las pruebas de validaciones
package com.orvian.api.validation;

// Verificaciones legibles de AssertJ
import static org.assertj.core.api.Assertions.assertThat;

// Anotación que marca un método como prueba
import org.junit.jupiter.api.Test;

// Pruebas del validador de contraseñas seguras
class ContrasenaSeguraValidatorTest {

    // Validador a probar; no usa el contexto, por eso se pasa nulo
    private final ContrasenaSeguraValidator validador = new ContrasenaSeguraValidator();

    // Marca el método como prueba
    @Test
    // Un valor nulo lo rechazan otras validaciones, así que este no se queja
    void aceptaUnValorNulo() {
        // Es válido para esta regla
        assertThat(validador.isValid(null, null)).isTrue();
    }

    // Marca el método como prueba
    @Test
    // Una contraseña común es inválida
    void rechazaUnaContrasenaComun() {
        // No es válida
        assertThat(validador.isValid("Password123", null)).isFalse();
    }

    // Marca el método como prueba
    @Test
    // Una contraseña razonable es válida
    void aceptaUnaContrasenaRazonable() {
        // Es válida
        assertThat(validador.isValid("Tormenta-Azul-47", null)).isTrue();
    }
}
