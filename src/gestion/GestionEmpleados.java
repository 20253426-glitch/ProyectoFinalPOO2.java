package gestion;

import clases.Constantes;
import clases.Empleado;
import utilitario.Util;

public class GestionEmpleados extends Gestion {
    private Empleado[] datos = new Empleado[50];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(Empleado x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public Empleado get(int i) { return datos[i]; }

    public Empleado buscarPorDni(String dni) {
        for (int i = 0; i < total; i++) if (get(i).getDni().equals(dni)) return get(i);
        return null;
    }

    public Empleado buscarPorUsuario(String usuario) {
        for (int i = 0; i < total; i++) if (get(i).getUsuario().equalsIgnoreCase(usuario)) return get(i);
        return null;
    }

    public Empleado login(String usuario, String clave) {
        for (int i = 0; i < total; i++) if (get(i).validarCredenciales(usuario, clave)) return get(i);
        return null;
    }

    public int contarRol(String rol) {
        int n = 0;
        for (int i = 0; i < total; i++) if (get(i).getRol().equals(rol)) n++;
        return n;
    }

    private String validar(Empleado e) {
        if (!Util.soloDigitos(e.getDni(), 8)) return "El DNI debe tener 8 dígitos.";
        if (Util.vacio(e.getNombres()) || Util.vacio(e.getApellidos())) return "Nombres y apellidos son obligatorios.";
        if (Util.vacio(e.getUsuario()) || Util.vacio(e.getClave())) return "Usuario y contraseña son obligatorios.";
        return null;
    }

    public String registrar(Empleado e) {
        String err = validar(e);
        if (err != null) return err;
        if (buscarPorDni(e.getDni()) != null) return "Ya existe un empleado con ese DNI.";
        if (buscarPorUsuario(e.getUsuario()) != null) return "Ya existe un empleado con ese usuario.";
        if (lleno()) return "No hay espacio para más empleados.";
        agregar(e);
        return null;
    }

    public String actualizar(Empleado nuevo) {
        Empleado e = buscarPorDni(nuevo.getDni());
        if (e == null) return "No se encontró el empleado con ese DNI.";
        String err = validar(nuevo);
        if (err != null) return err;
        Empleado otro = buscarPorUsuario(nuevo.getUsuario());
        if (otro != null && otro != e) return "Ya existe otro empleado con ese usuario.";
        if (!e.getRol().equals(nuevo.getRol()))
            return "El rol no puede cambiarse. Elimine al empleado y regístrelo con el rol correcto.";
        e.setNombres(nuevo.getNombres());
        e.setApellidos(nuevo.getApellidos());
        e.setUsuario(nuevo.getUsuario());
        e.setClave(nuevo.getClave());
        return null;
    }

    public String eliminar(String dni, Empleado usuarioActual) {
        for (int i = 0; i < total; i++) {
            if (get(i).getDni().equals(dni)) {
                if (get(i) == usuarioActual) return "No puede eliminar al usuario con el que inició sesión.";
                if (get(i).getRol().equals(Constantes.ROL_ADMIN) && contarRol(Constantes.ROL_ADMIN) == 1)
                    return "Debe quedar al menos un Administrador.";
                quitar(i);
                return null;
            }
        }
        return "No se encontró el empleado.";
    }
}
