package clases;

/** Prenda a producir (de un detalle o de un paquete) usada para calcular consumos. */
public class LineaConsumo {
    public final Prenda prenda;
    public final String color, talla;
    public final int cantidad;

    public LineaConsumo(Prenda prenda, String color, String talla, int cantidad) {
        this.prenda = prenda;
        this.color = color;
        this.talla = talla;
        this.cantidad = cantidad;
    }
}
