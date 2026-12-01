package clases;

import interfaces.Autenticable;

/** Empleado (superclase abstracta). Cada rol es una subclase y define sus permisos (polimorfismo). */
public abstract class Empleado implements Autenticable {
    protected String dni, nombres, apellidos, usuario, clave;

    protected Empleado(String dni, String nombres, String apellidos, String usuario, String clave) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.clave = clave;
    }

    public abstract String getRol();

    // Permisos por rol (RF09): cada subclase sobrescribe el que le corresponde.
    public boolean puedeAdministrar() { return false; }
    public boolean puedeVender() { return false; }
    public boolean puedeProducir() { return false; }

    @Override
    public boolean validarCredenciales(String usuario, String clave) {
        return this.usuario.equals(usuario) && this.clave.equals(clave);
    }

    public String getNombreCompleto() { return nombres + " " + apellidos; }
    public String getDni() { return dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    @Override public String toString() { return getNombreCompleto(); }
}
