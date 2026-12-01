package clases;

public class Institucional extends Cliente {
    public static final double DESCUENTO_LOGO = 0.08;

    public Institucional(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre, telefono, correo, direccion);
    }

    @Override public String getTipo() { return "Institucional"; }

    /** Precio especial en uniformes con logo: 8 % del subtotal de prendas. */
    @Override
    public double calcularDescuento(double subtotalPrendas, int cantidadPrendas, boolean incluyeLogo) {
        return incluyeLogo ? subtotalPrendas * DESCUENTO_LOGO : 0;
    }
}
