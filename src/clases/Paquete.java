package clases;

/** Paquete promocional: prendas y servicios incluidos con un precio cerrado. */
public class Paquete {
    private String codigo, nombre;
    private double precioPromocional;
    private ItemPaquete[] items = new ItemPaquete[10];
    private int nItems;
    private ServicioAcabado[] servicios = new ServicioAcabado[5];
    private int nServicios;

    public Paquete(String codigo, String nombre, double precioPromocional) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioPromocional = precioPromocional;
    }

    public boolean agregarItem(ItemPaquete it) {
        if (nItems == items.length) return false;
        items[nItems++] = it;
        return true;
    }

    public boolean agregarServicio(ServicioAcabado s) {
        if (nServicios == servicios.length) return false;
        for (int i = 0; i < nServicios; i++) if (servicios[i] == s) return false;
        servicios[nServicios++] = s;
        return true;
    }

    public void quitarUltimoItem() { if (nItems > 0) items[--nItems] = null; }
    public void quitarUltimoServicio() { if (nServicios > 0) servicios[--nServicios] = null; }

    public boolean usaPrenda(Prenda p) {
        for (int i = 0; i < nItems; i++) if (items[i].getPrenda() == p) return true;
        return false;
    }

    public boolean usaServicio(ServicioAcabado s) {
        for (int i = 0; i < nServicios; i++) if (servicios[i] == s) return true;
        return false;
    }

    public int totalPrendas() {
        int n = 0;
        for (int i = 0; i < nItems; i++) n += items[i].getCantidad();
        return n;
    }

    /** Copia el contenido (prendas y servicios) de otro paquete. */
    public void copiarContenidoDe(Paquete o) {
        items = new ItemPaquete[10];
        servicios = new ServicioAcabado[5];
        nItems = o.nItems;
        nServicios = o.nServicios;
        for (int i = 0; i < nItems; i++) items[i] = o.items[i];
        for (int i = 0; i < nServicios; i++) servicios[i] = o.servicios[i];
    }

    /** Indica si dos paquetes conservan las mismas prendas y servicios. */
    public boolean mismoContenido(Paquete o) {
        if (o == null || nItems != o.nItems || nServicios != o.nServicios) return false;
        for (int i = 0; i < nItems; i++) {
            ItemPaquete a = items[i], b = o.items[i];
            if (a.getPrenda() != b.getPrenda() || !a.getTalla().equals(b.getTalla())
                    || !a.getColor().equals(b.getColor()) || a.getCantidad() != b.getCantidad()) return false;
        }
        for (int i = 0; i < nServicios; i++) if (servicios[i] != o.servicios[i]) return false;
        return true;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecioPromocional() { return precioPromocional; }
    public void setPrecioPromocional(double p) { this.precioPromocional = p; }
    public ItemPaquete getItem(int i) { return items[i]; }
    public int getNItems() { return nItems; }
    public ServicioAcabado getServicio(int i) { return servicios[i]; }
    public int getNServicios() { return nServicios; }

    @Override public String toString() { return nombre; }
}
