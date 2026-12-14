package cl.elprofecarreno.app.dao.entity;

public enum Genero {
    ACCION("Accion"), COMEDIA("Comedia"), DRAMA("Drama"), TERROR("Terror"),
    CIENCIA_FICCION("CienciaFiccion"), ANIMACION("Animacion"), DOCUMENTAL("Documental");

    private final String valor;
    Genero(String v) { this.valor = v; }
    public String getValor() { return valor; }
    @Override public String toString() { return valor; }
    public static Genero fromValor(String v) {
        for (Genero g : values()) if (g.valor.equals(v)) return g;
        throw new IllegalArgumentException("Genero invalido: " + v);
    }
}