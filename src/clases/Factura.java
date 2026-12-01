package clases;

public class Factura extends Comprobante {
    private String ruc, razonSocial;

    public Factura(int numero, Fecha fecha, Pedido pedido, String ruc, String razonSocial) {
        super(numero, fecha, pedido);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    @Override public String getTipo() { return "FACTURA"; }
    @Override public String getSerie() { return "F001"; }

    @Override
    public String getDatosCliente() { return "Razón social: " + razonSocial + "    RUC: " + ruc; }
}
