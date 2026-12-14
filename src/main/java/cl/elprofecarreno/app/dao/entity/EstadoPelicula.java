package cl.elprofecarreno.app.dao.entity;

public enum EstadoPelicula {
    DISPONIBLE("Disponible"),
    RESERVADA("Reservada"),
    EN_ALQUILER("En alquiler"),
    DEVUELTA("Devuelta");

    private final String etiqueta;
    EstadoPelicula(String e) { this.etiqueta = e; }
    public String getEtiqueta() { return etiqueta; }

    public EstadoPelicula siguiente() {
        EstadoPelicula[] todos = values();
        int i = ordinal() + 1;
        return i < todos.length ? todos[i] : null;
    }
    public boolean esUltimo() { return this == DEVUELTA; }
    @Override public String toString() { return etiqueta; }

    public static EstadoPelicula fromEtiqueta(String s) {
        for (EstadoPelicula e : values()) if (e.etiqueta.equals(s)) return e;
        throw new IllegalArgumentException("Estado invalido: " + s);
    }
}