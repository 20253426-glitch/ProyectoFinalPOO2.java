package gestion;

import clases.Cliente;
import utilitario.Util;

public class GestionClientes extends Gestion {
    private Cliente[] datos = new Cliente[200];   // arreglo de objetos

    private boolean lleno() { return total == datos.length; }

    private void agregar(Cliente x) { datos[total++] = x; }

    /** Elimina la posición corriendo los demás elementos una posición a la izquierda. */
    private void quitar(int pos) {
        for (int j = pos; j < total - 1; j++) datos[j] = datos[j + 1];
        datos[--total] = null;
    }

    public Cliente get(int i) { return datos[i]; }

    public Cliente buscarPorDocumento(String doc) {
        for (int i = 0; i < total; i++) if (get(i).getDocumento().equals(doc)) return get(i);
        return null;
    }

    private String validar(Cliente c) {
        if (!Util.soloDigitos(c.getDocumento(), 8) && !Util.soloDigitos(c.getDocumento(), 11))
            return "El documento debe ser un DNI (8 dígitos) o un RUC (11 dígitos).";
        if (Util.vacio(c.getNombre())) return "El nombre o razón social es obligatorio.";
        if (Util.vacio(c.getTelefono()) || Util.vacio(c.getDireccion())) return "Teléfono y dirección son obligatorios.";
        if (Util.vacio(c.getCorreo()) || !c.getCorreo().contains("@")) return "Ingrese un correo electrónico válido.";
        return null;
    }

    public String registrar(Cliente c) {
        String err = validar(c);
        if (err != null) return err;
        if (buscarPorDocumento(c.getDocumento()) != null) return "Ya existe un cliente con ese documento.";
        if (lleno()) return "No hay espacio para más clientes.";
        agregar(c);
        return null;
    }

    public String actualizar(Cliente nuevo) {
        Cliente c = buscarPorDocumento(nuevo.getDocumento());
        if (c == null) return "No se encontró el cliente.";
        if (!c.getTipo().equals(nuevo.getTipo()))
            return "El tipo de cliente no puede cambiarse. Elimine el cliente y regístrelo con el tipo correcto.";
        String err = validar(nuevo);
        if (err != null) return err;
        c.setNombre(nuevo.getNombre());
        c.setTelefono(nuevo.getTelefono());
        c.setCorreo(nuevo.getCorreo());
        c.setDireccion(nuevo.getDireccion());
        return null;
    }

    public String eliminar(String doc) {
        for (int i = 0; i < total; i++) {
            if (get(i).getDocumento().equals(doc)) { quitar(i); return null; }
        }
        return "No se encontró el cliente.";
    }
}
