package clases;

import interfaces.Inventariable;

public class Tela implements Inventariable {
    private String codigo, tipo, color;
    private double metros, costoMetro, stockMinimo;

    public Tela(String codigo, String tipo, String color, double metros, double costoMetro, double stockMinimo) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.color = color;
        this.metros = metros;
        this.costoMetro = costoMetro;
        this.stockMinimo = stockMinimo;
    }

    @Override public String getCodigo() { return codigo; }
    @Override public String getDescripcion() { return tipo + " color " + color; }
    @Override public String getUnidad() { return "m"; }
    @Override public double getStock() { return metros; }
    @Override public double getStockMinimo() { return stockMinimo; }
    @Override public void descontar(double cantidad) { metros -= cantidad; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public void setMetros(double metros) { this.metros = metros; }
    public double getCostoMetro() { return costoMetro; }
    public void setCostoMetro(double costoMetro) { this.costoMetro = costoMetro; }
    public void setStockMinimo(double stockMinimo) { this.stockMinimo = stockMinimo; }

    @Override public String toString() { return getDescripcion(); }
}
