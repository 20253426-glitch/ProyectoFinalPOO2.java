package clases;

/** Cliente (superclase abstracta). El descuento se calcula de forma polimórfica. */
public abstract class Cliente {
    protected String documento, nombre, telefono, correo, direccion;

    public Cliente(String documento, String nombre, String telefono, String correo, String direccion) {
        this.documento = documento;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
    }

    public abstract String getTipo();

    /** Descuento en soles sobre el subtotal de prendas del pedido. */
    public abstract double calcularDescuento(double subtotalPrendas, int cantidadPrendas, boolean incluyeLogo);

    public String getDocumento() { return documento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    @Override public String toString() { return nombre + " (" + documento + ")"; }
}
