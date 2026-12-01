package gestion;

import clases.ServicioAcabado;
import utilitario.Util;

public class GestionServicios extends Gestion {
    private ServicioAcabado[] datos = new ServicioAcabado[30];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(ServicioAcabado x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public ServicioAcabado get(int i) { return datos[i]; }

    public ServicioAcabado buscarPorCodigo(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) return get(i);
        return null;
    }

    private String validar(ServicioAcabado s) {
        if (Util.vacio(s.getCodigo()) || Util.vacio(s.getNombre())) return "Código y nombre son obligatorios.";
        if (s.getPrecioPorPrenda() <= 0) return "El precio por prenda debe ser mayor que cero.";
        return null;
    }

    public String registrar(ServicioAcabado s) {
        String err = validar(s);
        if (err != null) return err;
        if (buscarPorCodigo(s.getCodigo()) != null) return "Ya existe un servicio con ese código.";
        if (lleno()) return "No hay espacio para más servicios.";
        agregar(s);
        return null;
    }

    public String actualizar(ServicioAcabado nuevo) {
        ServicioAcabado s = buscarPorCodigo(nuevo.getCodigo());
        if (s == null) return "No se encontró el servicio.";
        String err = validar(nuevo);
        if (err != null) return err;
        s.setNombre(nuevo.getNombre());
        s.setPrecioPorPrenda(nuevo.getPrecioPorPrenda());
        s.setEsLogo(nuevo.isEsLogo());
        return null;
    }

    public void eliminarPos(String codigo) {
        for (int i = 0; i < total; i++) if (get(i).getCodigo().equalsIgnoreCase(codigo)) { quitar(i); return; }
    }
}
