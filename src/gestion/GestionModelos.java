package gestion;

import clases.Casaca;
import clases.Jean;
import clases.Prenda;
import utilitario.Util;

public class GestionModelos extends Gestion {
    private Prenda[] datos = new Prenda[50];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(Prenda x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public Prenda get(int i) { return datos[i]; }

    public Prenda buscarPorCodigo(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) return get(i);
        return null;
    }

    private String validar(Prenda p) {
        if (Util.vacio(p.getCodigo()) || Util.vacio(p.getNombre()) || Util.vacio(p.getTipoTela()))
            return "Código, nombre y tela principal son obligatorios.";
        for (int i = 0; i < 4; i++)
            if (p.getConsumos()[i] <= 0) return "El consumo de tela de cada talla debe ser mayor que cero.";
        if (p.getPrecioVenta() <= 0) return "El precio de venta debe ser mayor que cero.";
        if (p.getMinutosConfeccion() <= 0) return "El tiempo de confección debe ser mayor que cero.";
        if (p.getCostoCostura() < 0) return "El costo de costura no puede ser negativo.";
        return null;
    }

    public String registrar(Prenda p) {
        String err = validar(p);
        if (err != null) return err;
        if (buscarPorCodigo(p.getCodigo()) != null) return "Ya existe un modelo con ese código.";
        if (lleno()) return "No hay espacio para más modelos.";
        agregar(p);
        return null;
    }

    public String actualizar(Prenda nueva) {
        Prenda p = buscarPorCodigo(nueva.getCodigo());
        if (p == null) return "No se encontró el modelo.";
        if (!p.getTipo().equals(nueva.getTipo()))
            return "El tipo de prenda no puede cambiarse. Elimine el modelo y regístrelo con el tipo correcto.";
        String err = validar(nueva);
        if (err != null) return err;
        p.setNombre(nueva.getNombre());
        p.setTipoTela(nueva.getTipoTela());
        p.setConsumos(nueva.getConsumos());
        p.setMinutosConfeccion(nueva.getMinutosConfeccion());
        p.setPrecioVenta(nueva.getPrecioVenta());
        p.setCostoCostura(nueva.getCostoCostura());
        p.setEstado(nueva.getEstado());
        p.setInsumoReq(nueva.getInsumoReq(), nueva.getCantInsumo());
        if (p instanceof Jean && nueva instanceof Jean) ((Jean) p).setCostoLavado(((Jean) nueva).getCostoLavado());
        if (p instanceof Casaca && nueva instanceof Casaca) {
            ((Casaca) p).setCostoForro(((Casaca) nueva).getCostoForro());
            ((Casaca) p).setCostoAvios(((Casaca) nueva).getCostoAvios());
        }
        return null;
    }

    public void eliminarPos(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) { quitar(i); return; }
    }
}
