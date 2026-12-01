package clases;

import interfaces.Imprimible;
import utilitario.Util;

/** Comprobante de pago (superclase abstracta de Boleta y Factura). */
public abstract class Comprobante implements Imprimible {
    private static int totalComprobantes = 0;   // atributo de clase: números emitidos

    protected int numero;
    protected Fecha fecha;
    protected Pedido pedido;
    protected double subtotal, descuento, igv, total, adelanto, saldo;

    protected Comprobante(int numero, Fecha fecha, Pedido pedido) {
        this.numero = numero;
        this.fecha = fecha;
        this.pedido = pedido;
        this.subtotal = pedido.calcularSubtotal();
        this.descuento = pedido.calcularDescuento();
        this.igv = pedido.calcularIGV();
        this.total = pedido.calcularTotal();
        this.adelanto = pedido.getAdelanto();
        this.saldo = total - adelanto;
    }

    /** Método de clase: siguiente número correlativo de comprobante. */
    public static int siguienteNumero() {
        totalComprobantes++;
        return totalComprobantes;
    }

    public abstract String getTipo();
    public abstract String getSerie();
    public abstract String getDatosCliente();

    public String getCodigo() { return getSerie() + "-" + String.format("%06d", numero); }
    public double getSubtotal() { return subtotal; }
    public double getDescuento() { return descuento; }
    public double getIgv() { return igv; }
    public double getTotal() { return total; }
    public double getAdelanto() { return adelanto; }
    public double getSaldo() { return saldo; }

    @Override
    public String imprimir() {
        String s = "========== " + getTipo() + " N° " + getCodigo() + " ==========\n";
        s += "Fecha: " + fecha + "    Pedido N° " + pedido.getNumero() + "\n";
        s += getDatosCliente() + "\n";
        s += "--------------------------------------------------------\n";
        for (int i = 0; i < pedido.getNDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            s += String.format("%-38s %4d x %8s = %10s\n", d.getPrenda().getNombre() + " " + d.getTalla() + " " + d.getColor(),
                    d.getCantidad(), Util.dinero(d.getPrecioUnit()), Util.dinero(d.getSubtotal()));
        }
        for (int i = 0; i < pedido.getNServicios(); i++) {
            LineaServicio l = pedido.getServicio(i);
            s += String.format("%-38s %4d x %8s = %10s\n", "Servicio: " + l.getServicio().getNombre(), l.getCantidad(),
                    Util.dinero(l.getPrecioUnit()), Util.dinero(l.getSubtotal()));
        }
        for (int i = 0; i < pedido.getNPaquetes(); i++) {
            LineaPaquete l = pedido.getPaquete(i);
            s += String.format("%-38s %4d x %8s = %10s\n", "Paquete: " + l.getPaquete().getNombre(), l.getCantidad(),
                    Util.dinero(l.getPrecioUnit()), Util.dinero(l.getSubtotal()));
        }
        s += "--------------------------------------------------------\n";
        s += String.format("%-40s %14s\n", "Subtotal", Util.dinero(subtotal));
        s += String.format("%-40s %14s\n", "Descuento (" + pedido.getCliente().getTipo() + ")", "- " + Util.dinero(descuento));
        s += String.format("%-40s %14s\n", "IGV (18%)", Util.dinero(igv));
        s += String.format("%-40s %14s\n", "TOTAL", Util.dinero(total));
        s += String.format("%-40s %14s\n", "Adelanto descontado", "- " + Util.dinero(adelanto));
        s += String.format("%-40s %14s\n", "SALDO A PAGAR", Util.dinero(saldo));
        return s;
    }
}
