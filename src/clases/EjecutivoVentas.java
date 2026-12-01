package clases;

public class EjecutivoVentas extends Empleado {
    public EjecutivoVentas(String dni, String nombres, String apellidos, String usuario, String clave) {
        super(dni, nombres, apellidos, usuario, clave);
    }

    @Override public String getRol() { return Constantes.ROL_VENTAS; }
    @Override public boolean puedeVender() { return true; }
}
