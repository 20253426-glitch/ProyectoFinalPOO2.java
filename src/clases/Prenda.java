package clases;

/** Modelo de prenda (superclase abstracta). Cada tipo calcula su costo de producción. */
public abstract class Prenda {
    protected String codigo, nombre, tipoTela, estado;
    protected double[] consumo;            // metros por prenda según talla S, M, L, XL
    protected int minutosConfeccion;
    protected double precioVenta, costoCostura;
    protected Insumo insumoReq;            // insumo requerido por prenda (opcional)
    protected double cantInsumo;

    public Prenda(String codigo, String nombre, String tipoTela, double[] consumo, int minutosConfeccion,
            double precioVenta, double costoCostura, String estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipoTela = tipoTela;
        this.consumo = consumo;
        this.minutosConfeccion = minutosConfeccion;
        this.precioVenta = precioVenta;
        this.costoCostura = costoCostura;
        this.estado = estado;
    }

    public abstract String getTipo();

    /** Costo de producir una prenda de la talla indicada (se sobrescribe en cada subclase). */
    public abstract double calcularCostoProduccion(String talla, double costoMetro);

    public String getDetalleExtra() { return ""; }

    public double getConsumo(String talla) {
        int i = Constantes.indiceTalla(talla);
        if (i < 0) return 0;
        return consumo[i];
    }
    public double[] getConsumos() { return consumo; }
    public void setConsumos(double[] consumo) { this.consumo = consumo; }

    protected double costoTela(String talla, double costoMetro) { return getConsumo(talla) * costoMetro; }

    public boolean isActivo() { return Constantes.ESTADOS_MODELO[0].equals(estado); }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoTela() { return tipoTela; }
    public void setTipoTela(String tipoTela) { this.tipoTela = tipoTela; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getMinutosConfeccion() { return minutosConfeccion; }
    public void setMinutosConfeccion(int m) { this.minutosConfeccion = m; }
    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }
    public double getCostoCostura() { return costoCostura; }
    public void setCostoCostura(double costoCostura) { this.costoCostura = costoCostura; }
    public Insumo getInsumoReq() { return insumoReq; }
    public double getCantInsumo() { return cantInsumo; }
    public void setInsumoReq(Insumo insumo, double cantidad) {
        this.insumoReq = insumo;
        this.cantInsumo = insumo == null ? 0 : cantidad;
    }

    @Override public String toString() { return codigo + " - " + nombre; }
}
