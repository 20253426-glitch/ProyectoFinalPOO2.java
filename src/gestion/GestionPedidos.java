package gestion;

import clases.*;
import interfaces.Inventariable;
import utilitario.Util;

/** Pedidos de producción: validación, flujo de estados, inventario y facturación. */
public class GestionPedidos extends Gestion {
    private Pedido[] datos = new Pedido[500];   // arreglo de objetos
    private final GestionTelas telas;
    private final GestionInsumos insumos;

    public GestionPedidos(GestionTelas telas, GestionInsumos insumos) {
        this.telas = telas;
        this.insumos = insumos;
    }

    public Pedido get(int i) { return datos[i]; }

    private boolean lleno() { return total == datos.length; }

    private void agregar(Pedido p) { datos[total++] = p; }

    public Pedido buscarPorNumero(int n) {
        for (int i = 0; i < total; i++) if (datos[i].getNumero() == n) return datos[i];
        return null;
    }

    public boolean tienePedidosDe(Cliente c) {
        for (int i = 0; i < total; i++) if (datos[i].getCliente() == c) return true;
        return false;
    }

    public boolean tienePedidosActivosCon(Prenda p) {
        for (int i = 0; i < total; i++) {
            if (!datos[i].esActivo()) continue;
            LineaConsumo[] ls = datos[i].expandir();
            for (int j = 0; j < ls.length; j++) if (ls[j].prenda == p) return true;
        }
        return false;
    }

    public boolean tienePedidosActivosCon(Paquete paquete) {
        for (int i = 0; i < total; i++) {
            Pedido p = datos[i];
            if (!p.esActivo()) continue;
            for (int j = 0; j < p.getNPaquetes(); j++) if (p.getPaquete(j).getPaquete() == paquete) return true;
        }
        return false;
    }

    public boolean tienePedidosActivosCon(ServicioAcabado servicio) {
        for (int i = 0; i < total; i++) {
            Pedido p = datos[i];
            if (!p.esActivo()) continue;
            for (int j = 0; j < p.getNServicios(); j++) if (p.getServicio(j).getServicio() == servicio) return true;
            for (int j = 0; j < p.getNPaquetes(); j++) {
                Paquete paquete = p.getPaquete(j).getPaquete();
                for (int k = 0; k < paquete.getNServicios(); k++) if (paquete.getServicio(k) == servicio) return true;
            }
        }
        return false;
    }

    // ---------- mayor y menor monto (recorrido de un arreglo de objetos) ----------
    public Pedido pedidoMayorMonto() {
        if (total == 0) return null;
        Pedido mayor = datos[0];
        for (int i = 1; i < total; i++) {
            if (datos[i].calcularTotal() > mayor.calcularTotal()) mayor = datos[i];
        }
        return mayor;
    }

    public Pedido pedidoMenorMonto() {
        if (total == 0) return null;
        Pedido menor = datos[0];
        for (int i = 1; i < total; i++) {
            if (datos[i].calcularTotal() < menor.calcularTotal()) menor = datos[i];
        }
        return menor;
    }

    // ---------- requerimientos de material ----------
    /** Materiales que necesita el pedido: telas (con 5 % de merma) e insumos. */
    public Requerimiento[] requerimientos(Pedido p) {
        LineaConsumo[] ls = p.expandir();
        Requerimiento[] r = new Requerimiento[ls.length * 2];
        int n = 0;
        for (int i = 0; i < ls.length; i++) {
            LineaConsumo l = ls[i];
            double metros = l.prenda.getConsumo(l.talla) * l.cantidad * (1 + Constantes.MERMA);
            Tela t = telas.buscarPorTipoColor(l.prenda.getTipoTela(), l.color);
            n = sumar(r, n, t, l.prenda.getTipoTela() + " color " + l.color, metros);
            Insumo ins = l.prenda.getInsumoReq();
            if (ins != null) n = sumar(r, n, ins, ins.getDescripcion(), l.prenda.getCantInsumo() * l.cantidad);
        }
        Requerimiento[] res = new Requerimiento[n];
        for (int i = 0; i < n; i++) res[i] = r[i];
        return res;
    }

    private int sumar(Requerimiento[] r, int n, Inventariable item, String desc, double cant) {
        for (int i = 0; i < n; i++) {
            if (r[i].item == item && (item != null || r[i].descripcion.equalsIgnoreCase(desc))) {
                r[i].cantidad += cant;
                return n;
            }
        }
        r[n] = new Requerimiento(item, desc, cant);
        return n + 1;
    }

    /** Material ya comprometido por pedidos Registrados o Confirmados (aún sin cortar). */
    public double reservado(Inventariable item) {
        double s = 0;
        for (int i = 0; i < total; i++) {
            String e = datos[i].getEstado();
            if (!e.equals(Constantes.REGISTRADO) && !e.equals(Constantes.CONFIRMADO)) continue;
            Requerimiento[] rs = requerimientos(datos[i]);
            for (int j = 0; j < rs.length; j++) if (rs[j].item == item) s += rs[j].cantidad;
        }
        return s;
    }

    private int prendasComprometidas(Fecha limite) {
        int n = 0;
        for (int i = 0; i < total; i++) {
            Pedido q = datos[i];
            if (q.ocupaCapacidad() && !q.getFechaEntrega().despuesDe(limite)) n += q.totalPrendas();
        }
        return n;
    }

    // ---------- RF05: validación y registro ----------
    /** Devuelve null si el pedido puede aceptarse, o el detalle de todas las causas de rechazo. */
    public String validar(Pedido p, Fecha hoy) {
        if (p == null) return "No se recibió un pedido para validar.";
        String e = "";
        boolean estructuraInvalida = false;
        if (p.getCliente() == null) e += "- Seleccione un cliente.\n";
        for (int i = 0; i < p.getNDetalles(); i++) {
            DetallePedido d = p.getDetalle(i);
            if (d == null) {
                e += "- El pedido contiene una línea de prenda vacía.\n";
                estructuraInvalida = true;
                continue;
            }
            if (d.getCantidad() <= 0) e += "- La cantidad de cada línea de prenda debe ser mayor que cero.\n";
            if (Constantes.indiceTalla(d.getTalla()) < 0) e += "- Seleccione una talla válida para cada prenda.\n";
            if (d.getPrenda() == null) {
                e += "- Cada línea debe tener un modelo de prenda.\n";
                estructuraInvalida = true;
            }
        }
        for (int i = 0; i < p.getNServicios(); i++) {
            LineaServicio l = p.getServicio(i);
            if (l == null || l.getServicio() == null) {
                e += "- Cada línea de servicio debe referir a un servicio existente.\n";
                estructuraInvalida = true;
                continue;
            }
            if (l.getCantidad() <= 0) e += "- La cantidad de cada servicio debe ser mayor que cero.\n";
        }
        for (int i = 0; i < p.getNPaquetes(); i++) {
            LineaPaquete l = p.getPaquete(i);
            if (l == null || l.getPaquete() == null) {
                e += "- Cada línea de paquete debe referir a un paquete existente.\n";
                estructuraInvalida = true;
                continue;
            }
            if (l.getCantidad() <= 0) e += "- La cantidad de paquetes debe ser mayor que cero.\n";
            for (int j = 0; j < l.getPaquete().getNItems(); j++) {
                ItemPaquete it = l.getPaquete().getItem(j);
                if (it == null || it.getPrenda() == null) {
                    e += "- El paquete «" + l.getPaquete().getNombre() + "» contiene un modelo de prenda inválido.\n";
                    estructuraInvalida = true;
                    break;
                }
            }
        }
        if (estructuraInvalida) return e.trim();
        int n = p.totalPrendas();
        for (int i = 0; i < p.getNServicios(); i++) {
            LineaServicio l = p.getServicio(i);
            if (l.getCantidad() > 0 && l.getCantidad() > n)
                e += "- La cantidad de prendas para un servicio no puede superar el total del pedido (" + n + ").\n";
        }
        if (n == 0) e += "- El pedido no tiene prendas.\n";
        else if (n < Constantes.MIN_PRENDAS)
            e += "- El pedido debe tener al menos " + Constantes.MIN_PRENDAS + " prendas (tiene " + n + ").\n";
        boolean fechaOk = false;
        if (p.getFechaEntrega() == null) e += "- Ingrese una fecha de entrega válida (dd/mm/aaaa).\n";
        else if (hoy.diasHasta(p.getFechaEntrega()) < Constantes.MIN_DIAS_ENTREGA)
            e += "- La fecha de entrega debe ser de al menos " + Constantes.MIN_DIAS_ENTREGA + " días desde hoy.\n";
        else fechaOk = true;

        LineaConsumo[] ls = p.expandir();
        for (int i = 0; i < ls.length; i++) {
            if (ls[i].prenda != null && !ls[i].prenda.isActivo()) {
                String msg = "- El modelo «" + ls[i].prenda.getNombre() + "» está Descontinuado y no puede incluirse en pedidos.\n";
                if (e.indexOf(msg) < 0) e += msg;
            }
        }
        if (n > 0) {
            Requerimiento[] rs = requerimientos(p);
            for (int i = 0; i < rs.length; i++) {
                Requerimiento r = rs[i];
                if (r.item == null) {
                    e += "- No existe la tela «" + r.descripcion + "» en el inventario.\n";
                    continue;
                }
                double disp = r.item.getStock() - reservado(r.item);
                if (r.cantidad > disp + 1e-9) {
                    e += "- Faltan " + Util.num(r.cantidad - disp) + " " + r.getUnidad() + " de " + r.descripcion + ".\n";
                }
            }
            if (fechaOk) {
                int cap = Constantes.PRENDAS_POR_DIA * hoy.diasHabilesHasta(p.getFechaEntrega());
                int libre = cap - prendasComprometidas(p.getFechaEntrega());
                if (n > libre) {
                    e += "- La planta no puede cumplir la fecha: capacidad disponible " + Math.max(libre, 0)
                            + " prendas hasta el " + p.getFechaEntrega() + " y el pedido requiere " + n + ".\n";
                }
            }
        }
        if (e.length() == 0) return null;
        return e.trim();
    }

    public String registrar(Pedido p, Fecha hoy) {
        String err = validar(p, hoy);
        if (err != null) return err;
        if (lleno()) return "No hay espacio para más pedidos.";
        capturarCostos(p);
        p.setFecha(hoy);
        p.setNumero(Pedido.siguienteNumero());
        String quien = "-";
        if (p.getEjecutivo() != null) quien = p.getEjecutivo().getNombreCompleto();
        p.agregarHistorial(hoy + " | Pedido registrado | " + quien);
        agregar(p);
        return null;
    }

    private double costoDe(Prenda pr, String talla, String color) {
        Tela t = telas.buscarPorTipoColor(pr.getTipoTela(), color);
        if (t == null) return 0;
        return pr.calcularCostoProduccion(talla, t.getCostoMetro());   // polimorfismo
    }

    private void capturarCostos(Pedido p) {
        for (int i = 0; i < p.getNDetalles(); i++) {
            DetallePedido d = p.getDetalle(i);
            d.setCostoUnit(costoDe(d.getPrenda(), d.getTalla(), d.getColor()));
        }
        for (int i = 0; i < p.getNPaquetes(); i++) {
            LineaPaquete lp = p.getPaquete(i);
            double c = 0;
            for (int j = 0; j < lp.getPaquete().getNItems(); j++) {
                ItemPaquete it = lp.getPaquete().getItem(j);
                c += costoDe(it.getPrenda(), it.getTalla(), it.getColor()) * it.getCantidad();
            }
            lp.setCostoUnit(c);
        }
    }

    // ---------- RF06: estados ----------
    public String confirmar(Pedido p, Empleado u, Fecha hoy) {
        if (!p.getEstado().equals(Constantes.REGISTRADO)) return "Solo se puede confirmar un pedido en estado Registrado.";
        p.setAdelanto(p.calcularAdelanto());
        p.cambiarEstado(Constantes.CONFIRMADO, u.getNombreCompleto(), hoy, "Adelanto 50 % cobrado: " + Util.dinero(p.getAdelanto()));
        return null;
    }

    public String iniciarCorte(Pedido p, Empleado jefe, Fecha hoy) {
        if (!p.getEstado().equals(Constantes.CONFIRMADO)) return "Solo se puede iniciar el corte de un pedido Confirmado.";
        Requerimiento[] rs = requerimientos(p);
        String e = "";
        for (int i = 0; i < rs.length; i++) {
            if (rs[i].item == null || rs[i].item.getStock() + 1e-9 < rs[i].cantidad) {
                double falta = rs[i].cantidad;
                if (rs[i].item != null) falta = rs[i].cantidad - rs[i].item.getStock();
                e += "- Faltan " + Util.num(falta) + " " + rs[i].getUnidad() + " de " + rs[i].descripcion + ".\n";
            }
        }
        if (e.length() > 0) return "No hay material suficiente para iniciar el corte:\n" + e.trim();
        double metros = 0;
        for (int i = 0; i < rs.length; i++) {
            rs[i].item.descontar(rs[i].cantidad);
            if (rs[i].item instanceof Tela) metros += rs[i].cantidad;
        }
        p.setFechaCorte(hoy);
        p.setJefe(jefe);
        p.setMetrosCortados(metros);
        p.setMetrosMerma(metros * Constantes.MERMA / (1 + Constantes.MERMA));
        p.cambiarEstado(Constantes.EN_CORTE, jefe.getNombreCompleto(), hoy, "Inventario descontado: " + Util.num(metros) + " m de tela");
        return null;
    }

    public String avanzar(Pedido p, Empleado u, Fecha hoy) {
        if (p.getEstado().equals(Constantes.EN_CORTE)) {
            p.cambiarEstado(Constantes.EN_CONFECCION, u.getNombreCompleto(), hoy, "");
            return null;
        }
        if (p.getEstado().equals(Constantes.EN_CONFECCION)) {
            if (!p.incluyeAcabado()) return "El pedido no incluye acabado: pase directamente al control de calidad.";
            p.cambiarEstado(Constantes.EN_ACABADO, u.getNombreCompleto(), hoy, "");
            return null;
        }
        return "El pedido no puede avanzar desde el estado «" + p.getEstado() + "».";
    }

    public String registrarDefectuosas(Pedido p, String talla, int cant, Empleado u, Fecha hoy) {
        if (!p.getEstado().equals(Constantes.EN_CONFECCION) && !p.getEstado().equals(Constantes.EN_ACABADO))
            return "El control de calidad se registra en las etapas En Confección o En Acabado.";
        int indice = Constantes.indiceTalla(talla);
        if (indice < 0) return "Seleccione una talla válida (S, M, L o XL).";
        if (cant <= 0) return "La cantidad debe ser mayor que cero.";
        if (p.getDefectuosas(indice) + cant > p.prendasDeTalla(talla))
            return "No puede haber más defectuosas que prendas de talla " + talla + " (" + p.prendasDeTalla(talla) + ").";
        p.registrarDefectuosas(talla, cant);
        p.agregarHistorial(hoy + " | Control de calidad | " + u.getNombreCompleto() + " | " + cant + " defectuosa(s) talla " + talla);
        return null;
    }

    public String reconfeccionar(Pedido p, Empleado u, Fecha hoy) {
        if (p.totalPendientes() == 0) return "No hay prendas defectuosas pendientes.";
        int n = p.totalPendientes();
        p.limpiarPendientes();
        p.agregarHistorial(hoy + " | Reconfección | " + u.getNombreCompleto() + " | " + n + " prenda(s) rehechas");
        return null;
    }

    public String aprobarCalidad(Pedido p, Empleado u, Fecha hoy) {
        if (!p.getEstado().equals(Constantes.EN_CONFECCION) && !p.getEstado().equals(Constantes.EN_ACABADO))
            return "El control de calidad se aprueba en las etapas En Confección o En Acabado.";
        if (p.getEstado().equals(Constantes.EN_CONFECCION) && p.incluyeAcabado())
            return "El pedido incluye acabado: debe pasar primero a En Acabado.";
        if (p.totalPendientes() > 0)
            return "Hay " + p.totalPendientes() + " prenda(s) defectuosa(s) por reconfeccionar.";
        p.cambiarEstado(Constantes.LISTO, u.getNombreCompleto(), hoy, "Todas las prendas aprobadas");
        return null;
    }

    // ---------- RF07: despacho y facturación ----------
    public String despachar(Pedido p, Empleado u, Fecha hoy, boolean factura, String ruc, String razon) {
        if (!p.getEstado().equals(Constantes.LISTO)) return "Solo se puede despachar un pedido Listo para Despacho.";
        if (factura) {
            if (!Util.soloDigitos(ruc == null ? "" : ruc.trim(), 11)) return "Para emitir Factura ingrese un RUC de 11 dígitos.";
            if (Util.vacio(razon)) return "Para emitir Factura ingrese la razón social.";
        }
        int num = Comprobante.siguienteNumero();
        Comprobante c;
        if (factura) c = new Factura(num, hoy, p, ruc.trim(), razon.trim());
        else c = new Boleta(num, hoy, p);
        p.setComprobante(c);
        p.setFechaEntregaReal(hoy);
        p.cambiarEstado(Constantes.ENTREGADO, u.getNombreCompleto(), hoy, c.getTipo() + " " + c.getCodigo());
        return null;
    }

    public String cancelar(Pedido p, Empleado u, Fecha hoy) {
        if (!p.esActivo()) return "Un pedido " + p.getEstado() + " no puede modificarse.";
        boolean antesCorte = p.getEstado().equals(Constantes.REGISTRADO) || p.getEstado().equals(Constantes.CONFIRMADO);
        String nota;
        if (p.getAdelanto() <= 0) nota = "Sin adelanto registrado";
        else if (antesCorte) { p.setAdelantoDevuelto(true); nota = "Adelanto devuelto: " + Util.dinero(p.getAdelanto()); }
        else { p.setAdelantoRetenido(true); nota = "Adelanto retenido: " + Util.dinero(p.getAdelanto()); }
        p.cambiarEstado(Constantes.CANCELADO, u.getNombreCompleto(), hoy, nota);
        return null;
    }
}
