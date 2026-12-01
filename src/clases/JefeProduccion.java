package clases;

public class JefeProduccion extends Empleado {
    public JefeProduccion(String dni, String nombres, String apellidos, String usuario, String clave) {
        super(dni, nombres, apellidos, usuario, clave);
    }

    @Override public String getRol() { return Constantes.ROL_PRODUCCION; }
    @Override public boolean puedeProducir() { return true; }
}
