package cl.elprofecarreno.app.dao.entity;

public enum Resolucion {
    SD("SD", 0), HD("HD", 500), UHD_4K("4K", 1500);
    private final String valor; private final double recargo;
    Resolucion(String v, double r) { this.valor = v; this.recargo = r; }
    public String getValor() { return valor; }
    public double getRecargo() { return recargo; }
    @Override public String toString() { return valor; }
    public static Resolucion fromValor(String v) {
        if ("UHD_4K".equals(v)) return UHD_4K;
        for (Resolucion r : values()) if (r.valor.equals(v)) return r;
        throw new IllegalArgumentException("Resolucion invalida: " + v);
    }
}