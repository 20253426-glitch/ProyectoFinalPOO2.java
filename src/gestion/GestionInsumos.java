package gestion;

import clases.Insumo;
import utilitario.Util;

public class GestionInsumos extends Gestion {
    private Insumo[] datos = new Insumo[100];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(Insumo x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public Insumo get(int i) { return datos[i]; }

    public Insumo buscarPorCodigo(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) return get(i);
        return null;
    }

    private String validar(Insumo x) {
        if (Util.vacio(x.getCodigo()) || Util.vacio(x.getNombre())) return "Código y nombre son obligatorios.";
        if (x.getStock() < 0 || x.getStockMinimo() < 0) return "El stock y el stock mínimo no pueden ser negativos.";
        return null;
    }

    public String registrar(Insumo x) {
        String err = validar(x);
        if (err != null) return err;
        if (buscarPorCodigo(x.getCodigo()) != null) return "Ya existe un insumo con ese código.";
        if (lleno()) return "No hay espacio para más insumos.";
        agregar(x);
        return null;
    }

    public String actualizar(Insumo nuevo) {
        Insumo x = buscarPorCodigo(nuevo.getCodigo());
        if (x == null) return "No se encontró el insumo.";
        String err = validar(nuevo);
        if (err != null) return err;
        x.setNombre(nuevo.getNombre());
        x.setStock(nuevo.getStock());
        x.setStockMinimo(nuevo.getStockMinimo());
        return null;
    }

    public void eliminarPos(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) { quitar(i); return; }
    }
}
