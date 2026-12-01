package clases;

public class Boleta extends Comprobante {
    public Boleta(int numero, Fecha fecha, Pedido pedido) { super(numero, fecha, pedido); }

    @Override public String getTipo() { return "BOLETA DE VENTA"; }
    @Override public String getSerie() { return "B001"; }

    @Override
    public String getDatosCliente() {
        return "Cliente: " + pedido.getCliente().getNombre() + "    Doc.: " + pedido.getCliente().getDocumento();
    }
}
