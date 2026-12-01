package clases;

public class Casaca extends Prenda {
    private double costoForro, costoAvios;

    public Casaca(String codigo, String nombre, String tipoTela, double[] consumo, int min, double precio,
            double costoCostura, String estado, double costoForro, double costoAvios) {
        super(codigo, nombre, tipoTela, consumo, min, precio, costoCostura, estado);
        this.costoForro = costoForro;
        this.costoAvios = costoAvios;
    }

    @Override public String getTipo() { return "Casaca"; }

    /** Casaca: tela + costura + forro + avíos (cierres y broches). */
    @Override
    public double calcularCostoProduccion(String talla, double costoMetro) {
        return costoTela(talla, costoMetro) + costoCostura + costoForro + costoAvios;
    }

    @Override public String getDetalleExtra() { return "Forro S/ " + costoForro + ", avíos S/ " + costoAvios; }
    public double getCostoForro() { return costoForro; }
    public void setCostoForro(double costoForro) { this.costoForro = costoForro; }
    public double getCostoAvios() { return costoAvios; }
    public void setCostoAvios(double costoAvios) { this.costoAvios = costoAvios; }
}
