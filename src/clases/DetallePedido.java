package clases;

/** Línea de un pedido: modelo, color, talla y cantidad. */
public class DetallePedido {
    private Prenda prenda;
    private String color, talla;
    private int cantidad;
    private double precioUnit;   // precio de venta al momento del pedido
    private double costoUnit;    // costo de producción al momento del pedido

    public DetallePedido(Prenda prenda, String color, String talla, int cantidad) {
        this.prenda = prenda;
        this.color = color;
        this.talla = talla;
        this.cantidad = cantidad;
        this.precioUnit = prenda.getPrecioVenta();
    }

    public double getSubtotal() { return precioUnit * cantidad; }
    public Prenda getPrenda() { return prenda; }
    public String getColor() { return color; }
    public String getTalla() { return talla; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnit() { return precioUnit; }
    public double getCostoUnit() { return costoUnit; }
    public void setCostoUnit(double costoUnit) { this.costoUnit = costoUnit; }
}
