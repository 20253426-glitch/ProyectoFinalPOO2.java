package clases;

/** Prenda incluida en un paquete promocional. */
public class ItemPaquete {
    private Prenda prenda;
    private String talla, color;
    private int cantidad;

    public ItemPaquete(Prenda prenda, String talla, String color, int cantidad) {
        this.prenda = prenda;
        this.talla = talla;
        this.color = color;
        this.cantidad = cantidad;
    }

    public Prenda getPrenda() { return prenda; }
    public String getTalla() { return talla; }
    public String getColor() { return color; }
    public int getCantidad() { return cantidad; }

    @Override public String toString() { return cantidad + " x " + prenda.getNombre() + " talla " + talla + " " + color; }
}
