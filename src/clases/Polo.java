package clases;

public class Polo extends Prenda {
    public Polo(String codigo, String nombre, String tipoTela, double[] consumo, int min, double precio,
            double costoCostura, String estado) {
        super(codigo, nombre, tipoTela, consumo, min, precio, costoCostura, estado);
    }

    @Override public String getTipo() { return "Polo"; }

    /** Polo: tela + costura. */
    @Override
    public double calcularCostoProduccion(String talla, double costoMetro) {
        return costoTela(talla, costoMetro) + costoCostura;
    }
}
