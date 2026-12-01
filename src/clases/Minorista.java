package clases;

public class Minorista extends Cliente {
    public Minorista(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre, telefono, correo, direccion);
    }

    @Override public String getTipo() { return "Minorista"; }

    @Override
    public double calcularDescuento(double subtotalPrendas, int cantidadPrendas, boolean incluyeLogo) {
        return 0;
    }
}
