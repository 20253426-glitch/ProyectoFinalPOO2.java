package clases;

/** Servicio de acabado aplicado a una cantidad de prendas del pedido. */
public class LineaServicio {
    private ServicioAcabado servicio;
    private int cantidad;
    private double precioUnit;
    private boolean logo;

    public LineaServicio(ServicioAcabado servicio, int cantidad) {
        this.servicio = servicio;
        this.cantidad = cantidad;
        this.precioUnit = servicio.getPrecioPorPrenda();
        this.logo = servicio.isEsLogo();
    }

    public double getSubtotal() { return precioUnit * cantidad; }
    public double getPrecioUnit() { return precioUnit; }
    public ServicioAcabado getServicio() { return servicio; }
    public boolean esLogo() { return logo; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
