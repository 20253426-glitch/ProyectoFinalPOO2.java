package clases;

public class Jean extends Prenda {
    private double costoLavado;

    public Jean(String codigo, String nombre, String tipoTela, double[] consumo, int min, double precio,
            double costoCostura, String estado, double costoLavado) {
        super(codigo, nombre, tipoTela, consumo, min, precio, costoCostura, estado);
        this.costoLavado = costoLavado;
    }

    @Override public String getTipo() { return "Jean"; }

    /** Jean: tela + costura + proceso de lavado. */
    @Override
    public double calcularCostoProduccion(String talla, double costoMetro) {
        return costoTela(talla, costoMetro) + costoCostura + costoLavado;
    }

    @Override public String getDetalleExtra() { return "Lavado S/ " + costoLavado; }
    public double getCostoLavado() { return costoLavado; }
    public void setCostoLavado(double costoLavado) { this.costoLavado = costoLavado; }
}
