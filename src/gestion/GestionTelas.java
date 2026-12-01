package gestion;

import clases.Tela;
import utilitario.Util;

public class GestionTelas extends Gestion {
    private Tela[] datos = new Tela[100];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(Tela x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public Tela get(int i) { return datos[i]; }

    public Tela buscarPorCodigo(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) return get(i);
        return null;
    }

    public Tela buscarPorTipoColor(String tipo, String color) {
        for (int i = 0; i < total; i++)
            if (get(i).getTipo().equalsIgnoreCase(tipo) && get(i).getColor().equalsIgnoreCase(color)) return get(i);
        return null;
    }

    /** Tipos de tela distintos registrados. */
    public String[] tipos() {
        String[] r = new String[total];
        int n = 0;
        for (int i = 0; i < total; i++) {
            boolean ya = false;
            for (int j = 0; j < n; j++) if (r[j].equalsIgnoreCase(get(i).getTipo())) ya = true;
            if (!ya) r[n++] = get(i).getTipo();
        }
        String[] s = new String[n];
        for (int i = 0; i < n; i++) s[i] = r[i];
        return s;
    }

    /** Colores disponibles de un tipo de tela. */
    public String[] colores(String tipo) {
        String[] r = new String[total];
        int n = 0;
        for (int i = 0; i < total; i++) if (get(i).getTipo().equalsIgnoreCase(tipo)) r[n++] = get(i).getColor();
        String[] s = new String[n];
        for (int i = 0; i < n; i++) s[i] = r[i];
        return s;
    }

    private String validar(Tela t) {
        if (Util.vacio(t.getCodigo()) || Util.vacio(t.getTipo()) || Util.vacio(t.getColor()))
            return "Código, tipo y color son obligatorios.";
        if (t.getStock() < 0 || t.getStockMinimo() < 0) return "Los metros y el stock mínimo no pueden ser negativos.";
        if (t.getCostoMetro() <= 0) return "El costo por metro debe ser mayor que cero.";
        return null;
    }

    public String registrar(Tela t) {
        String err = validar(t);
        if (err != null) return err;
        if (buscarPorCodigo(t.getCodigo()) != null) return "Ya existe una tela con ese código.";
        if (buscarPorTipoColor(t.getTipo(), t.getColor()) != null) return "Ya existe esa tela con ese color.";
        if (lleno()) return "No hay espacio para más telas.";
        agregar(t);
        return null;
    }

    public String actualizar(Tela nueva) {
        Tela t = buscarPorCodigo(nueva.getCodigo());
        if (t == null) return "No se encontró la tela.";
        String err = validar(nueva);
        if (err != null) return err;
        Tela otra = buscarPorTipoColor(nueva.getTipo(), nueva.getColor());
        if (otra != null && otra != t) return "Ya existe otra tela con ese tipo y color.";
        t.setTipo(nueva.getTipo());
        t.setColor(nueva.getColor());
        t.setMetros(nueva.getStock());
        t.setCostoMetro(nueva.getCostoMetro());
        t.setStockMinimo(nueva.getStockMinimo());
        return null;
    }

    public void eliminarPos(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) { quitar(i); return; }
    }
}
