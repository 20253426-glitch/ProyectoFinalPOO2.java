package clases;

import interfaces.Inventariable;

/** Cantidad de un material (tela o insumo) que necesita un pedido. */
public class Requerimiento {
    public final Inventariable item;     // null si el material no existe en el inventario
    public final String descripcion;
    public double cantidad;

    public Requerimiento(Inventariable item, String descripcion, double cantidad) {
        this.item = item;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
    }

    public String getUnidad() { return item == null ? "m" : item.getUnidad(); }
}
