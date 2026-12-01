package utilitario;

/** Tabla de acumulación basada en arreglos: clave de texto -> varios valores numéricos. */
public class Acumulador {
    private String[] claves = new String[200];
    private double[][] valores;
    private int n;
    private final int cols;

    public Acumulador(int cols) {
        this.cols = cols;
        valores = new double[200][cols];
    }

    public double[] obtener(String clave) {
        for (int i = 0; i < n; i++) if (claves[i].equals(clave)) return valores[i];
        if (n == claves.length) return new double[cols];
        claves[n] = clave;
        return valores[n++];
    }

    public int tamano() { return n; }
    public String clave(int i) { return claves[i]; }
    public double[] valores(int i) { return valores[i]; }

    /** Ordena alfabéticamente por clave (burbuja). */
    public void ordenar() {
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (claves[j].compareTo(claves[j + 1]) > 0) {
                    String c = claves[j]; claves[j] = claves[j + 1]; claves[j + 1] = c;
                    double[] v = valores[j]; valores[j] = valores[j + 1]; valores[j + 1] = v;
                }
            }
        }
    }
}
