package gestion;

/** Resultado de un reporte: columnas y filas para mostrar en una tabla. */
public class Reporte {
    public final String[] columnas;
    public final Object[][] filas;

    public Reporte(String[] columnas, Object[][] filas) {
        this.columnas = columnas;
        this.filas = filas;
    }
}
