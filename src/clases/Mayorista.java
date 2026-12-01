package clases;

public class Mayorista extends Cliente {
    public static final int MIN_PRENDAS_DESCUENTO = 200;
    public static final double DESCUENTO = 0.10;

    public Mayorista(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre, telefono, correo, direccion);
    }

    @Override public String getTipo() { return "Mayorista"; }

    /** Descuento por volumen: 10 % del subtotal de prendas desde 200 prendas por pedido. */
    @Override
    public double calcularDescuento(double subtotalPrendas, int cantidadPrendas, boolean incluyeLogo) {
        return cantidadPrendas >= MIN_PRENDAS_DESCUENTO ? subtotalPrendas * DESCUENTO : 0;
    }
}
