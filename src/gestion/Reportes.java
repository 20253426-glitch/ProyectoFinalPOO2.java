package gestion;

import clases.*;
import utilitario.Acumulador;
import utilitario.Util;

/** RF08: reportes gerenciales generados a partir de los arreglos de objetos. */
public class Reportes {
    private final GestionPedidos pedidos;
    private final GestionEmpleados empleados;
    private final GestionTelas telas;
    private final GestionInsumos insumos;

    public Reportes(GestionPedidos pedidos, GestionEmpleados empleados, GestionTelas telas, GestionInsumos insumos) {
        this.pedidos = pedidos;
        this.empleados = empleados;
        this.telas = telas;
        this.insumos = insumos;
    }

    /** Producción por modelo, talla y color en un rango de fechas (pedidos desde el corte). */
    public Reporte produccion(Fecha desde, Fecha hasta) {
        Acumulador a = new Acumulador(1);
        int total = 0;
        for (int i = 0; i < pedidos.total(); i++) {
            Pedido p = pedidos.get(i);
            if (p.getFechaCorte() == null || !p.getFechaCorte().entre(desde, hasta) || p.getMetrosCortados() <= 0) continue;
            LineaConsumo[] ls = p.expandir();
            for (int j = 0; j < ls.length; j++) {
                a.obtener(ls[j].prenda.getNombre() + ";" + ls[j].talla + ";" + ls[j].color)[0] += ls[j].cantidad;
                total += ls[j].cantidad;
            }
        }
        a.ordenar();
        Object[][] f = new Object[a.tamano() + 1][];
        for (int i = 0; i < a.tamano(); i++) {
            String[] k = a.clave(i).split(";");
            f[i] = new Object[]{k[0], k[1], k[2], (int) a.valores(i)[0]};
        }
        f[a.tamano()] = new Object[]{"TOTAL", "", "", total};
        return new Reporte(new String[]{"Modelo", "Talla", "Color", "Prendas producidas"}, f);
    }

    /** Consumo de tela, merma y defectuosas por pedido. */
    public Reporte consumo(Fecha desde, Fecha hasta) {
        int n = 0;
        for (int i = 0; i < pedidos.total(); i++) {
            Pedido p = pedidos.get(i);
            if (p.getFechaCorte() != null && p.getFechaCorte().entre(desde, hasta) && p.getMetrosCortados() > 0) n++;
        }
        Object[][] f = new Object[n + 1][];
        int k = 0, defTot = 0;
        double mt = 0, mm = 0;
        for (int i = 0; i < pedidos.total(); i++) {
            Pedido p = pedidos.get(i);
            if (p.getFechaCorte() == null || !p.getFechaCorte().entre(desde, hasta) || p.getMetrosCortados() <= 0) continue;
            f[k++] = new Object[]{p.getNumero(), p.getCliente().getNombre(), Util.num2(p.getMetrosCortados()),
                Util.num2(p.getMetrosMerma()), p.totalDefectuosas()};
            mt += p.getMetrosCortados();
            mm += p.getMetrosMerma();
            defTot += p.totalDefectuosas();
        }
        f[n] = new Object[]{"TOTAL", "", Util.num2(mt), Util.num2(mm), defTot};
        return new Reporte(new String[]{"Pedido", "Cliente", "Tela consumida (m)", "Merma (m)", "Prendas defectuosas"}, f);
    }

    /** Telas e insumos por debajo del stock mínimo. */
    public Reporte stockMinimo() {
        int n = 0;
        for (int i = 0; i < telas.total(); i++) if (telas.get(i).bajoMinimo()) n++;
        for (int i = 0; i < insumos.total(); i++) if (insumos.get(i).bajoMinimo()) n++;
        Object[][] f = new Object[n + 1][];
        int k = 0;
        for (int i = 0; i < telas.total(); i++) {
            Tela t = telas.get(i);
            if (t.bajoMinimo()) {
                double faltante = t.getStockMinimo() - t.getStock();
                f[k++] = new Object[]{"Tela", t.getCodigo(), t.getDescripcion(), Util.num2(t.getStock()),
                    Util.num2(t.getStockMinimo()), Util.num2(faltante)};
            }
        }
        for (int i = 0; i < insumos.total(); i++) {
            Insumo x = insumos.get(i);
            if (x.bajoMinimo()) {
                double faltante = x.getStockMinimo() - x.getStock();
                f[k++] = new Object[]{"Insumo", x.getCodigo(), x.getDescripcion(), Util.num2(x.getStock()),
                    Util.num2(x.getStockMinimo()), Util.num2(faltante)};
            }
        }
        // No se suman faltantes de telas (metros) con faltantes de insumos (unidades).
        f[n] = new Object[]{"TOTAL", "", "Registros bajo mínimo: " + n, "", "", ""};
        return new Reporte(new String[]{"Tipo", "Código", "Descripción", "Stock", "Mínimo", "Faltante"}, f);
    }

    /** Pedidos vendidos por ejecutivo y pedidos entregados a tiempo por jefe de producción. */
    public Reporte productividad(Fecha desde, Fecha hasta) {
        Object[][] f = new Object[empleados.total() + 1][];
        int totalVendidos = 0, totalEntregados = 0, totalATiempo = 0;
        double totalMonto = 0;
        for (int i = 0; i < empleados.total(); i++) {
            Empleado e = empleados.get(i);
            int vendidos = 0, entregados = 0, aTiempo = 0;
            double monto = 0;
            for (int j = 0; j < pedidos.total(); j++) {
                Pedido p = pedidos.get(j);
                if (p.getEjecutivo() == e && p.getFecha().entre(desde, hasta) && !p.getEstado().equals(Constantes.CANCELADO)) {
                    vendidos++;
                    monto += p.calcularTotal();
                }
                if (p.getJefe() == e && p.getFechaEntregaReal() != null && p.getFechaEntregaReal().entre(desde, hasta)) {
                    entregados++;
                    if (!p.getFechaEntregaReal().despuesDe(p.getFechaEntrega())) aTiempo++;
                }
            }
            boolean ve = e.getRol().equals(Constantes.ROL_VENTAS), pr = e.getRol().equals(Constantes.ROL_PRODUCCION);
            if (ve) { totalVendidos += vendidos; totalMonto += monto; }
            if (pr) { totalEntregados += entregados; totalATiempo += aTiempo; }
            f[i] = new Object[]{e.getNombreCompleto(), e.getRol(), ve ? vendidos : "-", ve ? Util.dinero(monto) : "-",
                pr ? entregados : "-", pr ? aTiempo : "-"};
        }
        f[empleados.total()] = new Object[]{"TOTAL", "", totalVendidos, Util.dinero(totalMonto), totalEntregados, totalATiempo};
        return new Reporte(new String[]{"Empleado", "Rol", "Pedidos vendidos", "Monto vendido", "Pedidos entregados", "Entregados a tiempo"}, f);
    }

    /** Ingresos y margen de pedidos entregados en el rango (precio de venta frente a costo de producción). */
    public Reporte ingresos(Fecha desde, Fecha hasta) {
        double[] ing = new double[5], cos = new double[5];   // Polo, Jean, Casaca, Servicios, Paquetes
        double desc = 0;
        for (int i = 0; i < pedidos.total(); i++) {
            Pedido p = pedidos.get(i);
            if (p.getFechaEntregaReal() == null || !p.getFechaEntregaReal().entre(desde, hasta)) continue;
            for (int j = 0; j < p.getNDetalles(); j++) {
                DetallePedido d = p.getDetalle(j);
                int t = 0;
                for (int k = 0; k < Constantes.TIPOS_PRENDA.length; k++) if (Constantes.TIPOS_PRENDA[k].equals(d.getPrenda().getTipo())) t = k;
                ing[t] += d.getSubtotal();
                cos[t] += d.getCostoUnit() * d.getCantidad();
            }
            ing[3] += p.subtotalServicios();
            for (int j = 0; j < p.getNPaquetes(); j++) {
                ing[4] += p.getPaquete(j).getSubtotal();
                cos[4] += p.getPaquete(j).getCostoUnit() * p.getPaquete(j).getCantidad();
            }
            desc += p.calcularDescuento();
        }
        String[] nom = {"Polos", "Jeans", "Casacas", "Servicios de acabado", "Paquetes promocionales"};
        Object[][] f = new Object[nom.length + 4][];
        double ti = 0, tc = 0;
        for (int i = 0; i < nom.length; i++) {
            f[i] = new Object[]{nom[i], Util.dinero(ing[i]), Util.dinero(cos[i]), Util.dinero(ing[i] - cos[i])};
            ti += ing[i];
            tc += cos[i];
        }
        f[nom.length] = new Object[]{"(-) Descuentos a clientes", Util.dinero(-desc), "-", Util.dinero(-desc)};
        ti -= desc;
        f[nom.length + 1] = new Object[]{"TOTAL (sin IGV)", Util.dinero(ti), Util.dinero(tc), Util.dinero(ti - tc)};
        f[nom.length + 2] = new Object[]{"Margen %", "", "", ti > 0 ? Util.num((ti - tc) / ti * 100) + " %" : "0.0 %"};
        f[nom.length + 3] = new Object[]{"Nota: el costo de los servicios de acabado no se registra", "", "", ""};
        return new Reporte(new String[]{"Concepto", "Ingreso", "Costo de producción", "Margen"}, f);
    }
}
