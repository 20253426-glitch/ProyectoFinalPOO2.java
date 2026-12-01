package clases;

import interfaces.Inventariable;

/** Insumo o avío (botones, cierres, etiquetas, hilos). */
public class Insumo implements Inventariable {
    private String codigo, nombre;
    private double stock, stockMinimo;

    public Insumo(String codigo, String nombre, double stock, double stockMinimo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    @Override public String getCodigo() { return codigo; }
    @Override public String getDescripcion() { return nombre; }
    @Override public String getUnidad() { return "unid."; }
    @Override public double getStock() { return stock; }
    @Override public double getStockMinimo() { return stockMinimo; }
    @Override public void descontar(double cantidad) { stock -= cantidad; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setStock(double stock) { this.stock = stock; }
    public void setStockMinimo(double stockMinimo) { this.stockMinimo = stockMinimo; }

    @Override public String toString() { return nombre; }
}
