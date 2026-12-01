package clases;

import interfaces.Facturable;
import interfaces.Imprimible;
import utilitario.Util;

/** Pedido de producción: líneas, estado, historial y cálculo de importes. Implementa dos interfaces. */
public class Pedido implements Facturable, Imprimible {
    private static int totalPedidos = 0;   // atributo de clase: números de pedido emitidos

    private int numero;
    private Fecha fecha, fechaEntrega, fechaCorte, fechaEntregaReal;
    private Cliente cliente;
    private Empleado ejecutivo, jefe;
    private String estado = Constantes.REGISTRADO;

    private DetallePedido[] detalles = new DetallePedido[40];
    private int nDet;
    private LineaServicio[] servicios = new LineaServicio[10];
    private int nSer;
    private LineaPaquete[] paquetes = new LineaPaquete[10];
    private int nPaq;

    private double adelanto;
    private boolean adelantoDevuelto, adelantoRetenido;
    private int[] defectuosas = new int[4];   // total de prendas defectuosas por talla
    private int[] pendientes = new int[4];    // defectuosas aún por reconfeccionar
    private double metrosCortados, metrosMerma;
    private String[] historial = new String[80];
    private int nHis;
    private Comprobante comprobante;

    /** Constructor predeterminado: pedido vacío (el cliente y la entrega se asignan después). */
    public Pedido() { }

    /** Constructor sobrecargado: pedido con cliente y fecha de entrega. */
    public Pedido(Cliente cliente, Fecha fechaEntrega) {
        this.cliente = cliente;
        this.fechaEntrega = fechaEntrega;
    }

    /** Método de clase: entrega el siguiente número correlativo de pedido. */
    public static int siguienteNumero() {
        totalPedidos++;
        return totalPedidos;
    }

    public static int getTotalPedidos() { return totalPedidos; }

    // ---------- líneas ----------
    public boolean agregarDetalle(DetallePedido d) {
        for (int i = 0; i < nDet; i++) {
            DetallePedido x = detalles[i];
            if (x.getPrenda() == d.getPrenda() && x.getColor().equals(d.getColor()) && x.getTalla().equals(d.getTalla())) {
                x.setCantidad(x.getCantidad() + d.getCantidad());
                return true;
            }
        }
        if (nDet == detalles.length) return false;
        detalles[nDet++] = d;
        return true;
    }

    /** Sobrecarga: agrega la línea indicando directamente sus datos. */
    public boolean agregarDetalle(Prenda prenda, String color, String talla, int cantidad) {
        return agregarDetalle(new DetallePedido(prenda, color, talla, cantidad));
    }

    public boolean agregarServicio(LineaServicio s) {
        for (int i = 0; i < nSer; i++) {
            if (servicios[i].getServicio() == s.getServicio()) {
                servicios[i].setCantidad(servicios[i].getCantidad() + s.getCantidad());
                return true;
            }
        }
        if (nSer == servicios.length) return false;
        servicios[nSer++] = s;
        return true;
    }

    public boolean agregarPaquete(LineaPaquete p) {
        for (int i = 0; i < nPaq; i++) {
            if (paquetes[i].getPaquete() == p.getPaquete()) {
                paquetes[i].setCantidad(paquetes[i].getCantidad() + p.getCantidad());
                return true;
            }
        }
        if (nPaq == paquetes.length) return false;
        paquetes[nPaq++] = p;
        return true;
    }

    /** Quita una línea según su posición en la lista (prendas, luego servicios, luego paquetes). */
    public void quitarLinea(int fila) {
        if (fila < nDet) {
            for (int j = fila; j < nDet - 1; j++) detalles[j] = detalles[j + 1];
            detalles[--nDet] = null;
        } else if (fila < nDet + nSer) {
            int f = fila - nDet;
            for (int j = f; j < nSer - 1; j++) servicios[j] = servicios[j + 1];
            servicios[--nSer] = null;
        } else {
            int f = fila - nDet - nSer;
            for (int j = f; j < nPaq - 1; j++) paquetes[j] = paquetes[j + 1];
            paquetes[--nPaq] = null;
        }
    }

    // ---------- consultas ----------
    public int totalPrendas() {
        int n = 0;
        for (int i = 0; i < nDet; i++) n += detalles[i].getCantidad();
        for (int i = 0; i < nPaq; i++) n += paquetes[i].getPaquete().totalPrendas() * paquetes[i].getCantidad();
        return n;
    }

    public LineaConsumo[] expandir() {
        int n = nDet;
        for (int i = 0; i < nPaq; i++) n += paquetes[i].getPaquete().getNItems();
        LineaConsumo[] r = new LineaConsumo[n];
        int k = 0;
        for (int i = 0; i < nDet; i++) {
            DetallePedido d = detalles[i];
            r[k++] = new LineaConsumo(d.getPrenda(), d.getColor(), d.getTalla(), d.getCantidad());
        }
        for (int i = 0; i < nPaq; i++) {
            for (int j = 0; j < paquetes[i].getPaquete().getNItems(); j++) {
                ItemPaquete it = paquetes[i].getPaquete().getItem(j);
                r[k++] = new LineaConsumo(it.getPrenda(), it.getColor(), it.getTalla(), it.getCantidad() * paquetes[i].getCantidad());
            }
        }
        return r;
    }

    public int prendasDeTalla(String talla) {
        int n = 0;
        LineaConsumo[] ls = expandir();
        for (int i = 0; i < ls.length; i++) if (ls[i].talla.equals(talla)) n += ls[i].cantidad;
        return n;
    }

    public boolean incluyeAcabado() {
        if (nSer > 0) return true;
        for (int i = 0; i < nPaq; i++) if (paquetes[i].getPaquete().getNServicios() > 0) return true;
        return false;
    }

    public boolean incluyeLogo() {
        for (int i = 0; i < nSer; i++) if (servicios[i].esLogo()) return true;
        for (int i = 0; i < nPaq; i++) {
            for (int j = 0; j < paquetes[i].getPaquete().getNServicios(); j++) {
                if (paquetes[i].getPaquete().getServicio(j).isEsLogo()) return true;
            }
        }
        return false;
    }

    public boolean esActivo() {
        return !Constantes.ENTREGADO.equals(estado) && !Constantes.CANCELADO.equals(estado);
    }

    public boolean ocupaCapacidad() {
        int e = Constantes.indiceEstado(estado);
        return e >= 0 && e <= Constantes.indiceEstado(Constantes.EN_ACABADO);
    }

    // ---------- importes (Facturable) ----------
    public double subtotalPrendas() {
        double s = 0;
        for (int i = 0; i < nDet; i++) s += detalles[i].getSubtotal();
        return s;
    }

    public double subtotalServicios() {
        double s = 0;
        for (int i = 0; i < nSer; i++) s += servicios[i].getSubtotal();
        return s;
    }

    public double subtotalPaquetes() {
        double s = 0;
        for (int i = 0; i < nPaq; i++) s += paquetes[i].getSubtotal();
        return s;
    }

    @Override public double calcularSubtotal() { return subtotalPrendas() + subtotalServicios() + subtotalPaquetes(); }

    /** El descuento lo calcula el cliente según su tipo (polimorfismo). */
    @Override
    public double calcularDescuento() {
        if (cliente == null) return 0;
        return cliente.calcularDescuento(subtotalPrendas(), totalPrendas(), incluyeLogo());
    }

    @Override public double calcularIGV() { return (calcularSubtotal() - calcularDescuento()) * Constantes.IGV; }
    @Override public double calcularTotal() { return calcularSubtotal() - calcularDescuento() + calcularIGV(); }
    public double calcularAdelanto() { return calcularTotal() * Constantes.PORC_ADELANTO; }

    // ---------- estado e historial ----------
    public void cambiarEstado(String nuevo, String usuario, Fecha hoy, String nota) {
        String linea = hoy + " | " + estado + " → " + nuevo + " | " + usuario;
        if (nota != null && !nota.isEmpty()) linea += " | " + nota;
        estado = nuevo;
        agregarHistorial(linea);
    }

    public void agregarHistorial(String linea) {
        if (nHis < historial.length) historial[nHis++] = linea;
    }

    public void registrarDefectuosas(String talla, int cant) {
        int i = Constantes.indiceTalla(talla);
        if (i < 0) return;
        defectuosas[i] += cant;
        pendientes[i] += cant;
    }

    public int totalDefectuosas() { int n = 0; for (int i = 0; i < 4; i++) n += defectuosas[i]; return n; }
    public int totalPendientes() { int n = 0; for (int i = 0; i < 4; i++) n += pendientes[i]; return n; }
    public void limpiarPendientes() { pendientes = new int[4]; }
    public int getDefectuosas(int i) { return defectuosas[i]; }
    public int getPendientes(int i) { return pendientes[i]; }

    // ---------- Imprimible ----------
    @Override
    public String imprimir() {
        String s = "PEDIDO N.º " + numero + "  —  Estado: " + estado + "\n";
        s += "Cliente: " + cliente + " [" + cliente.getTipo() + "]\n";
        s += "Registrado por: " + (ejecutivo == null ? "-" : ejecutivo.getNombreCompleto())
                + "   Jefe de producción: " + (jefe == null ? "(sin asignar)" : jefe.getNombreCompleto()) + "\n";
        s += "Fecha: " + fecha + "   Entrega solicitada: " + fechaEntrega;
        if (fechaCorte != null) s += "   Inicio de corte: " + fechaCorte;
        if (fechaEntregaReal != null) s += "   Entregado el: " + fechaEntregaReal;
        s += "\n\n";
        for (int i = 0; i < nDet; i++) {
            DetallePedido d = detalles[i];
            s += String.format("  %4d x %s talla %s %s\n", d.getCantidad(), d.getPrenda().getNombre(), d.getTalla(), d.getColor());
        }
        for (int i = 0; i < nSer; i++) {
            s += String.format("  %4d x Servicio: %s\n", servicios[i].getCantidad(), servicios[i].getServicio().getNombre());
        }
        for (int i = 0; i < nPaq; i++) {
            s += String.format("  %4d x Paquete: %s\n", paquetes[i].getCantidad(), paquetes[i].getPaquete().getNombre());
        }
        s += "\nSubtotal " + Util.dinero(calcularSubtotal()) + "  Descuento " + Util.dinero(calcularDescuento())
                + "  IGV " + Util.dinero(calcularIGV()) + "  TOTAL " + Util.dinero(calcularTotal()) + "\n";
        String nota = "";
        if (adelantoDevuelto) nota = " (devuelto)";
        else if (adelantoRetenido) nota = " (retenido)";
        s += "Adelanto: " + Util.dinero(adelanto) + nota + "\n";
        if (metrosCortados > 0) {
            s += "Tela cortada: " + Util.num2(metrosCortados) + " m (merma " + Util.num2(metrosMerma) + " m)\n";
        }
        if (totalDefectuosas() > 0) {
            s += "Defectuosas: " + totalDefectuosas() + "  |  Pendientes de reconfección: " + totalPendientes() + "\n";
        }
        s += "\nHISTORIAL\n";
        for (int i = 0; i < nHis; i++) s += "  " + historial[i] + "\n";
        return s;
    }

    // ---------- getters y setters ----------
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public Fecha getFecha() { return fecha; }
    public void setFecha(Fecha fecha) { this.fecha = fecha; }
    public Fecha getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(Fecha f) { this.fechaEntrega = f; }
    public Fecha getFechaCorte() { return fechaCorte; }
    public void setFechaCorte(Fecha f) { this.fechaCorte = f; }
    public Fecha getFechaEntregaReal() { return fechaEntregaReal; }
    public void setFechaEntregaReal(Fecha f) { this.fechaEntregaReal = f; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Empleado getEjecutivo() { return ejecutivo; }
    public void setEjecutivo(Empleado e) { this.ejecutivo = e; }
    public Empleado getJefe() { return jefe; }
    public void setJefe(Empleado j) { this.jefe = j; }
    public String getEstado() { return estado; }
    public double getAdelanto() { return adelanto; }
    public void setAdelanto(double a) { this.adelanto = a; }
    public boolean isAdelantoDevuelto() { return adelantoDevuelto; }
    public void setAdelantoDevuelto(boolean b) { this.adelantoDevuelto = b; }
    public boolean isAdelantoRetenido() { return adelantoRetenido; }
    public void setAdelantoRetenido(boolean b) { this.adelantoRetenido = b; }
    public double getMetrosCortados() { return metrosCortados; }
    public void setMetrosCortados(double m) { this.metrosCortados = m; }
    public double getMetrosMerma() { return metrosMerma; }
    public void setMetrosMerma(double m) { this.metrosMerma = m; }
    public Comprobante getComprobante() { return comprobante; }
    public void setComprobante(Comprobante c) { this.comprobante = c; }
    public DetallePedido getDetalle(int i) { return detalles[i]; }
    public int getNDetalles() { return nDet; }
    public LineaServicio getServicio(int i) { return servicios[i]; }
    public int getNServicios() { return nSer; }
    public LineaPaquete getPaquete(int i) { return paquetes[i]; }
    public int getNPaquetes() { return nPaq; }
    public String getHistorial(int i) { return historial[i]; }
    public int getNHistorial() { return nHis; }
}
