// Paquete de las utilidades compartidas
package com.orvian.api.util;

// Quita las tildes separando las letras de sus acentos
import java.text.Normalizer;
// Lista de elementos
import java.util.ArrayList;
// Convierte un arreglo en lista
import java.util.Arrays;
// Conjunto de búsqueda rápida
import java.util.HashSet;
// Interfaz de lista
import java.util.List;
// Idioma neutro para pasar a minúsculas
import java.util.Locale;
// Interfaz de conjunto
import java.util.Set;

// Detecta contraseñas fáciles de adivinar: las más comunes, sus variantes con símbolos, las repetidas y las secuenciales
public final class ContrasenasComunes {

    // Una palabra común solo cuenta como raíz si tiene al menos este largo
    private static final int LARGO_MINIMO_RAIZ = 4;
    // Si la contraseña es una palabra común con a lo sumo estos caracteres más, sigue siendo fácil de adivinar
    private static final int RESTO_MAXIMO = 4;
    // Largo mínimo para considerar una repetición o una secuencia
    private static final int LARGO_MINIMO_PATRON = 6;
    // Contraseñas y palabras comunes, ya simplificadas: minúsculas, sin tildes ni símbolos
    private static final Set<String> COMUNES = new HashSet<>(Arrays.asList(
            "password",
            "123456",
            "12345678",
            "123456789",
            "1234567890",
            "12345",
            "1234567",
            "1234",
            "111111",
            "000000",
            "123123",
            "654321",
            "666666",
            "121212",
            "112233",
            "123321",
            "987654321",
            "11111111",
            "12341234",
            "1q2w3e4r",
            "1qaz2wsx",
            "1q2w3e",
            "qwerty",
            "qwertyuiop",
            "qwerty123",
            "qwe123",
            "123qwe",
            "qazwsx",
            "zxcvbnm",
            "zxcvbn",
            "asdfgh",
            "asdfghjkl",
            "asdf1234",
            "abc123",
            "abc12345",
            "abcd1234",
            "iloveyou",
            "letmein",
            "welcome",
            "monkey",
            "dragon",
            "football",
            "baseball",
            "soccer",
            "master",
            "shadow",
            "sunshine",
            "princess",
            "superman",
            "batman",
            "michael",
            "jordan",
            "charlie",
            "jessica",
            "daniel",
            "andrew",
            "hunter",
            "trustno1",
            "starwars",
            "computer",
            "freedom",
            "summer",
            "whatever",
            "login",
            "admin",
            "admin123",
            "administrator",
            "root",
            "user",
            "guest",
            "test",
            "test123",
            "changeme",
            "secret",
            "default",
            "pass",
            "pass123",
            "contrasena",
            "clave",
            "hola",
            "hola123",
            "holamundo",
            "holahola",
            "estudiante",
            "universidad",
            "usuario",
            "orvian",
            "correo",
            "peru",
            "lima",
            "amor",
            "teamo",
            "tequiero",
            "bienvenido",
            "bienvenida",
            "futbol",
            "barcelona",
            "realmadrid",
            "alianzalima",
            "universitario"));

    // Clase de utilidades: no se crean objetos
    private ContrasenasComunes() {
    }

    // Indica si una contraseña es fácil de adivinar
    public static boolean esDebil(String contrasena) {
        // Un valor vacío lo rechazan otras validaciones
        if (contrasena == null || contrasena.isBlank()) {
            // No se considera débil aquí
            return false;
        }
        // Versión simplificada: sin tildes, mayúsculas ni símbolos
        String simple = simplificar(contrasena, false);
        // Versión que además deshace los reemplazos típicos, como @ por a o 0 por o
        String disfrazada = simplificar(contrasena, true);
        // Una contraseña hecha solo de símbolos no tiene contenido
        if (simple.isEmpty()) {
            // Es débil
            return true;
        }
        // Una repetición o una secuencia simple es débil
        if (esRepeticionOSecuencia(simple)) {
            // Es débil
            return true;
        }
        // Es débil si coincide con una común en cualquiera de las dos versiones
        return coincide(simple) || coincide(disfrazada);
    }

    // Indica si la contraseña contiene el nombre o partes del correo de la persona
    public static boolean contieneDatosPersonales(String contrasena, String correo, String nombre) {
        // Sin contraseña no hay nada que comprobar
        if (contrasena == null) {
            // No contiene datos personales
            return false;
        }
        // Contraseña simplificada para comparar
        String clave = simplificar(contrasena, false);
        // Partes del correo y del nombre que no deberían aparecer en la contraseña
        for (String parte : partesPersonales(correo, nombre)) {
            // Solo cuentan las partes de al menos 4 caracteres
            if (parte.length() >= LARGO_MINIMO_RAIZ && clave.contains(parte)) {
                // La contraseña contiene un dato personal
                return true;
            }
        }
        // No se encontró ningún dato personal
        return false;
    }

    // Indica si el texto es una palabra común o una palabra común con muy pocos caracteres más
    private static boolean coincide(String texto) {
        // Coincidencia exacta
        if (COMUNES.contains(texto)) {
            // Es común
            return true;
        }
        // Coincidencia con una raíz común y pocos caracteres adicionales
        for (String raiz : COMUNES) {
            // La raíz debe ser lo bastante larga y el resto, corto
            if (raiz.length() >= LARGO_MINIMO_RAIZ && texto.contains(raiz) && texto.length() - raiz.length() <= RESTO_MAXIMO) {
                // Es una variante de una común
                return true;
            }
        }
        // No se parece a ninguna común
        return false;
    }

    // Indica si el texto es un mismo carácter repetido o una secuencia ascendente o descendente
    private static boolean esRepeticionOSecuencia(String texto) {
        // Los textos cortos no se evalúan
        if (texto.length() < LARGO_MINIMO_PATRON) {
            // No es un patrón
            return false;
        }
        // Diferencia entre los dos primeros caracteres
        int paso = texto.charAt(1) - texto.charAt(0);
        // Solo hay repetición si la diferencia es cero y secuencia si es uno o menos uno
        if (paso != 0 && paso != 1 && paso != -1) {
            // No es un patrón
            return false;
        }
        // Todas las diferencias deben ser iguales
        for (int i = 1; i < texto.length() - 1; i++) {
            // Si alguna cambia, no es un patrón
            if (texto.charAt(i + 1) - texto.charAt(i) != paso) {
                // No es un patrón
                return false;
            }
        }
        // Es una repetición o una secuencia
        return true;
    }

    // Reúne las partes del correo y del nombre que no deberían estar en la contraseña
    private static List<String> partesPersonales(String correo, String nombre) {
        // Lista de partes
        List<String> partes = new ArrayList<>();
        // Si hay correo, se usa la parte anterior a la arroba
        if (correo != null) {
            // Posición de la arroba
            int arroba = correo.indexOf('@');
            // Parte local del correo
            String local = arroba > 0 ? correo.substring(0, arroba) : correo;
            // Cada trozo separado por puntos o guiones cuenta por separado
            for (String trozo : local.split("[^A-Za-z0-9]+")) {
                // Agrega el trozo simplificado
                partes.add(simplificar(trozo, false));
            }
        }
        // Si hay nombre, cada palabra cuenta por separado
        if (nombre != null) {
            // Recorre las palabras del nombre
            for (String palabra : nombre.trim().split("\\s+")) {
                // Agrega la palabra simplificada
                partes.add(simplificar(palabra, false));
            }
        }
        // Devuelve las partes
        return partes;
    }

    // Pasa a minúsculas, quita tildes y símbolos y, opcionalmente, deshace los reemplazos típicos
    private static String simplificar(String texto, boolean deshacerReemplazos) {
        // Quita las tildes y pasa a minúsculas
        String limpio = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        // Resultado
        StringBuilder resultado = new StringBuilder();
        // Recorre cada carácter
        for (char original : limpio.toCharArray()) {
            // Deshace el reemplazo si corresponde
            char letra = deshacerReemplazos ? sustituir(original) : original;
            // Solo se conservan letras y números
            if ((letra >= 'a' && letra <= 'z') || (letra >= '0' && letra <= '9')) {
                // Agrega el carácter
                resultado.append(letra);
            }
        }
        // Devuelve el texto simplificado
        return resultado.toString();
    }

    // Deshace los reemplazos más típicos de símbolos y números por letras
    private static char sustituir(char caracter) {
        // Según el carácter
        switch (caracter) {
            // La arroba y el 4 se parecen a la a
            case '@':
            case '4':
                return 'a';
            // El dólar y el 5 se parecen a la s
            case '$':
            case '5':
                return 's';
            // El 0 se parece a la o
            case '0':
                return 'o';
            // El 1 se parece a la i
            case '1':
                return 'i';
            // El 3 se parece a la e
            case '3':
                return 'e';
            // El 7 se parece a la t
            case '7':
                return 't';
            // Los demás quedan igual
            default:
                return caracter;
        }
    }
}
