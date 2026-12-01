package utilitario;

import java.util.Locale;

/** Validaciones y formatos de uso general (métodos de clase: se llaman con Util.metodo()). */
public class Util {
    public static String dinero(double v) { return String.format(Locale.US, "S/ %,.2f", v); }
    public static String num(double v) { return String.format(Locale.US, "%.1f", v); }
    public static String num2(double v) { return String.format(Locale.US, "%.2f", v); }

    public static boolean vacio(String s) { return s == null || s.trim().isEmpty(); }

    /** Sobrecarga 1: texto formado solo por dígitos y de un largo exacto (DNI, RUC). */
    public static boolean soloDigitos(String s, int largo) {
        if (s == null || s.length() != largo) return false;
        return soloDigitos(s);
    }

    /** Sobrecarga 2: texto no vacío formado solo por dígitos, de cualquier largo. */
    public static boolean soloDigitos(String s) {
        if (s == null || s.length() == 0) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }

    /** Número entero de hasta 9 dígitos, sin signo. */
    public static boolean esEntero(String s) {
        if (s == null) return false;
        String t = s.trim();
        return t.length() <= 9 && soloDigitos(t);
    }

    /** Número decimal sin signo, con punto o coma, p. ej. 12.50 */
    public static boolean esDecimal(String s) {
        if (s == null) return false;
        String t = s.trim().replace(',', '.');
        if (t.length() == 0 || t.length() > 12) return false;
        int puntos = 0, digitos = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '.') puntos++;
            else if (Character.isDigit(c)) digitos++;
            else return false;
        }
        return puntos <= 1 && digitos > 0;
    }

    /** Convierte un texto ya validado con esEntero. */
    public static int aEntero(String s) { return Integer.parseInt(s.trim()); }

    /** Convierte un texto ya validado con esDecimal. */
    public static double aDecimal(String s) { return Double.parseDouble(s.trim().replace(',', '.')); }

    // ---- mensajes de error para los formularios (devuelven null si el dato es correcto) ----
    public static String errorRequerido(String txt, String campo) {
        if (vacio(txt)) return "El campo «" + campo + "» es obligatorio.";
        return null;
    }

    public static String errorEntero(String txt, String campo) {
        if (!esEntero(txt)) return "El campo «" + campo + "» debe ser un número entero.";
        if (aEntero(txt) <= 0) return "El campo «" + campo + "» debe ser mayor que cero.";
        return null;
    }

    public static String errorPositivo(String txt, String campo) {
        if (!esDecimal(txt)) return "El campo «" + campo + "» debe ser un número (ej.: 12.50).";
        if (aDecimal(txt) <= 0) return "El campo «" + campo + "» debe ser mayor que cero.";
        return null;
    }

    public static String errorNoNegativo(String txt, String campo) {
        if (!esDecimal(txt)) return "El campo «" + campo + "» debe ser un número no negativo (ej.: 12.50).";
        return null;
    }

    /** Cantidad de líneas de un texto. */
    public static int contarLineas(String texto) {
        int n = 1;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == '\n') n++;
        }
        return n;
    }
}
