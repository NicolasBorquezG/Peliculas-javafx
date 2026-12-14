package cl.elprofecarreno.app.dao.entity;

public enum EstadoConservacion {
    NUEVO("Nuevo", 500), BUENO("Bueno", 0), REGULAR("Regular", -300), MALO("Malo", -700);
    private final String valor; private final double ajuste;
    EstadoConservacion(String v, double a) { this.valor = v; this.ajuste = a; }
    public String getValor() { return valor; }
    public double getAjuste() { return ajuste; }
    @Override public String toString() { return valor; }
    public static EstadoConservacion fromValor(String v) {
        for (EstadoConservacion e : values()) if (e.valor.equalsIgnoreCase(v)) return e;
        throw new IllegalArgumentException("Estado de conservacion invalido: " + v);
    }
}