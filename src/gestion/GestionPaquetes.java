package gestion;

import clases.Paquete;
import utilitario.Util;

public class GestionPaquetes extends Gestion {
    private Paquete[] datos = new Paquete[30];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(Paquete x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public Paquete get(int i) { return datos[i]; }

    public Paquete buscarPorCodigo(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) return get(i);
        return null;
    }

    private String validar(Paquete p) {
        if (Util.vacio(p.getCodigo()) || Util.vacio(p.getNombre())) return "Código y nombre son obligatorios.";
        if (p.getPrecioPromocional() <= 0) return "El precio promocional debe ser mayor que cero.";
        if (p.getNItems() == 0) return "El paquete debe incluir al menos una prenda.";
        return null;
    }

    public String registrar(Paquete p) {
        String err = validar(p);
        if (err != null) return err;
        if (buscarPorCodigo(p.getCodigo()) != null) return "Ya existe un paquete con ese código.";
        if (lleno()) return "No hay espacio para más paquetes.";
        agregar(p);
        return null;
    }

    public String actualizar(Paquete nuevo) {
        Paquete p = buscarPorCodigo(nuevo.getCodigo());
        if (p == null) return "No se encontró el paquete.";
        String err = validar(nuevo);
        if (err != null) return err;
        p.setNombre(nuevo.getNombre());
        p.setPrecioPromocional(nuevo.getPrecioPromocional());
        p.copiarContenidoDe(nuevo);
        return null;
    }

    public void eliminarPos(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) { quitar(i); return; }
    }
}
