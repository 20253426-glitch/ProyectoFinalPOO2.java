package clases;

public class Administrador extends Empleado {
    public Administrador(String dni, String nombres, String apellidos, String usuario, String clave) {
        super(dni, nombres, apellidos, usuario, clave);
    }

    @Override public String getRol() { return Constantes.ROL_ADMIN; }
    @Override public boolean puedeAdministrar() { return true; }
}
