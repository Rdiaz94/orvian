// Paquete de las pruebas de utilidades
package com.orvian.api.util;

// Verificaciones legibles de AssertJ
import static org.assertj.core.api.Assertions.assertThat;

// Anotación que marca un método como prueba
import org.junit.jupiter.api.Test;
// Repite una prueba con varios valores
import org.junit.jupiter.params.ParameterizedTest;
// Valores de texto para la prueba repetida
import org.junit.jupiter.params.provider.ValueSource;

// Pruebas de la detección de contraseñas débiles, sin Spring ni base de datos
class ContrasenasComunesTest {

    // Marca el método como prueba que se repite con cada valor
    @ParameterizedTest
    // Contraseñas que están en la lista de las más comunes
    @ValueSource(strings = {"password", "12345678", "qwertyuiop", "iloveyou"})
    // Deben rechazarse
    void rechazaLasContrasenasMasComunes(String contrasena) {
        // Es débil
        assertThat(ContrasenasComunes.esDebil(contrasena)).isTrue();
    }

    // Marca el método como prueba que se repite con cada valor
    @ParameterizedTest
    // Variantes con mayúsculas, símbolos, números o tildes
    @ValueSource(strings = {"P@ssw0rd", "@qwerty@25", "Password123", "Contraseña2026", "qwerty123"})
    // Deben rechazarse aunque parezcan distintas
    void rechazaLasVariantesConSimbolosYNumeros(String contrasena) {
        // Es débil
        assertThat(ContrasenasComunes.esDebil(contrasena)).isTrue();
    }

    // Marca el método como prueba que se repite con cada valor
    @ParameterizedTest
    // Repeticiones, secuencias y solo símbolos
    @ValueSource(strings = {"aaaaaaaa", "abcdefgh", "87654321", "!!!!!!!!"})
    // Deben rechazarse
    void rechazaRepeticionesYSecuencias(String contrasena) {
        // Es débil
        assertThat(ContrasenasComunes.esDebil(contrasena)).isTrue();
    }

    // Marca el método como prueba que se repite con cada valor
    @ParameterizedTest
    // Contraseñas razonables, incluidas las de demostración del proyecto
    @ValueSource(strings = {"Tormenta-Azul-47", "Cuaderno!Verde92", "Clave-nueva-987", "Nueva-12345", "Clave-123456", "Clave-654321", "Monkey-Island-2024!"})
    // Deben aceptarse
    void aceptaContrasenasRazonables(String contrasena) {
        // No es débil
        assertThat(ContrasenasComunes.esDebil(contrasena)).isFalse();
    }

    // Marca el método como prueba
    @Test
    // Un valor vacío no se evalúa aquí: de eso se encargan otras validaciones
    void noEvaluaUnValorVacio() {
        // Nulo
        assertThat(ContrasenasComunes.esDebil(null)).isFalse();
        // Solo espacios
        assertThat(ContrasenasComunes.esDebil("   ")).isFalse();
    }

    // Marca el método como prueba
    @Test
    // Detecta el nombre y partes del correo dentro de la contraseña
    void detectaElNombreYElCorreo() {
        // Contiene el nombre de pila
        assertThat(ContrasenasComunes.contieneDatosPersonales("Carlos2026!", "carlos.garcia@uni.pe", "Carlos García")).isTrue();
        // Contiene el apellido sin tilde y con otra capitalización
        assertThat(ContrasenasComunes.contieneDatosPersonales("GARCIA-2026", "carlos.garcia@uni.pe", "Carlos García")).isTrue();
    }

    // Marca el método como prueba
    @Test
    // No marca como personal una contraseña que no contiene esos datos
    void noDetectaDatosQueNoEstan() {
        // No contiene nada personal
        assertThat(ContrasenasComunes.contieneDatosPersonales("Tormenta-Azul-47", "carlos.garcia@uni.pe", "Carlos García")).isFalse();
        // Las partes de menos de 4 caracteres no cuentan
        assertThat(ContrasenasComunes.contieneDatosPersonales("Clave-123456", "ana@correo.com", "Ana Pérez")).isFalse();
    }
}
