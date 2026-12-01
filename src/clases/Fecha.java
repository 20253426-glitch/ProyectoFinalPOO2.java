package clases;

import utilitario.Util;

/** Fecha con día, mes y año. Todos los cálculos se hacen con ciclos y condiciones simples. */
public class Fecha {
    private int dia, mes, anio;

    /** Constructor predeterminado: la fecha de hoy. */
    public Fecha() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        this.dia = c.get(java.util.Calendar.DAY_OF_MONTH);
        this.mes = c.get(java.util.Calendar.MONTH) + 1;
        this.anio = c.get(java.util.Calendar.YEAR);
    }

    /** Constructor sobrecargado: una fecha concreta. */
    public Fecha(int dia, int mes, int anio) {
        this.dia = dia;
        this.mes = mes;
        this.anio = anio;
    }

    public static Fecha hoy() { return new Fecha(); }

    /** Convierte "dd/mm/aaaa" en Fecha; devuelve null si el texto no es una fecha válida. */
    public static Fecha parse(String texto) {
        if (texto == null) return null;
        String[] p = texto.trim().split("/");
        if (p.length != 3) return null;
        for (int i = 0; i < 3; i++) {
            String t = p[i].trim();
            if (!Util.soloDigitos(t) || t.length() > 4) return null;
        }
        Fecha f = new Fecha(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()));
        if (f.esValida()) return f;
        return null;
    }

    private static boolean esBisiesto(int a) { return (a % 4 == 0 && a % 100 != 0) || a % 400 == 0; }

    private static int diasDelMes(int m, int a) {
        if (m == 2) return esBisiesto(a) ? 29 : 28;
        if (m == 4 || m == 6 || m == 9 || m == 11) return 30;
        return 31;
    }

    public boolean esValida() {
        if (anio < 2000 || anio > 2100) return false;
        if (mes < 1 || mes > 12) return false;
        return dia >= 1 && dia <= diasDelMes(mes, anio);
    }

    /** Días transcurridos desde el 01/01/2000 (sirve para comparar y restar fechas). */
    public int dias() {
        int n = 0;
        for (int a = 2000; a < anio; a++) n += esBisiesto(a) ? 366 : 365;
        for (int m = 1; m < mes; m++) n += diasDelMes(m, anio);
        return n + dia - 1;
    }

    public int diasHasta(Fecha otra) { return otra.dias() - dias(); }

    /** Días hábiles (lunes a viernes) desde mañana hasta la fecha indicada, inclusive. */
    public int diasHabilesHasta(Fecha otra) {
        int total = diasHasta(otra);
        int inicio = dias();
        int n = 0;
        for (int i = 1; i <= total; i++) {
            int diaSemana = (inicio + i + 5) % 7;   // 0 = lunes ... 6 = domingo (el 01/01/2000 fue sábado)
            if (diaSemana < 5) n++;
        }
        return n;
    }

    public Fecha sumarDias(int n) {
        int d = dia + n, m = mes, a = anio;
        while (d > diasDelMes(m, a)) {
            d -= diasDelMes(m, a);
            m++;
            if (m > 12) { m = 1; a++; }
        }
        while (d < 1) {
            m--;
            if (m < 1) { m = 12; a--; }
            d += diasDelMes(m, a);
        }
        return new Fecha(d, m, a);
    }

    public boolean antesDe(Fecha o) { return dias() < o.dias(); }
    public boolean despuesDe(Fecha o) { return dias() > o.dias(); }
    public boolean entre(Fecha desde, Fecha hasta) { return dias() >= desde.dias() && dias() <= hasta.dias(); }

    public int getDia() { return dia; }
    public int getMes() { return mes; }
    public int getAnio() { return anio; }

    @Override
    public String toString() { return String.format("%02d/%02d/%04d", dia, mes, anio); }
}
