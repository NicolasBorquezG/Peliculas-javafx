package cl.elprofecarreno.app.dao.entity;

public enum FormatoDisco {
    DVD("DVD", 2500), BLU_RAY("BluRay", 3500), UHD_4K("4K", 5000);
    private final String valor; private final double base;
    FormatoDisco(String v, double b) { this.valor = v; this.base = b; }
    public String getValor() { return valor; }
    public double getBase() { return base; }
    @Override public String toString() { return valor; }
    public static FormatoDisco fromValor(String v) {
        if ("BLU_RAY".equals(v)) return BLU_RAY;
        for (FormatoDisco f : values()) if (f.valor.equals(v)) return f;
        throw new IllegalArgumentException("Formato invalido: " + v);
    }
}