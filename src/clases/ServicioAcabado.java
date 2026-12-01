package clases;

public class ServicioAcabado {
    private String codigo, nombre;
    private double precioPorPrenda;
    private boolean esLogo;   // estampado o bordado de logo

    public ServicioAcabado(String codigo, String nombre, double precioPorPrenda, boolean esLogo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioPorPrenda = precioPorPrenda;
        this.esLogo = esLogo;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecioPorPrenda() { return precioPorPrenda; }
    public void setPrecioPorPrenda(double p) { this.precioPorPrenda = p; }
    public boolean isEsLogo() { return esLogo; }
    public void setEsLogo(boolean esLogo) { this.esLogo = esLogo; }

    @Override public String toString() { return nombre; }
}
