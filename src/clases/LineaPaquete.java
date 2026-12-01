package clases;

public class LineaPaquete {
    private Paquete paquete;
    private int cantidad;
    private double precioUnit;
    private double costoUnit;

    public LineaPaquete(Paquete paquete, int cantidad) {
        this.paquete = paquete;
        this.cantidad = cantidad;
        this.precioUnit = paquete.getPrecioPromocional();
    }

    public double getSubtotal() { return precioUnit * cantidad; }
    public double getPrecioUnit() { return precioUnit; }
    public Paquete getPaquete() { return paquete; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getCostoUnit() { return costoUnit; }
    public void setCostoUnit(double costoUnit) { this.costoUnit = costoUnit; }
}
