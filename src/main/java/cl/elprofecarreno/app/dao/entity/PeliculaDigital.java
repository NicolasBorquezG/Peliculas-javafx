package cl.elprofecarreno.app.dao.entity;

public class PeliculaDigital extends Pelicula {
    public static final String TIPO = "Digital";
    private static final double COSTO_BASE  = 1500;
    private static final double COSTO_HORA  = 50;
    private Resolucion resolucion;
    private int horasAlquiler;

    public PeliculaDigital(String codigo, String titulo, int anio, int duracionMinutos,
                           Genero genero, Cliente cliente,
                           Resolucion resolucion, int horasAlquiler) {
        super(codigo, titulo, anio, duracionMinutos, genero, cliente);
        setResolucion(resolucion);
        setHorasAlquiler(horasAlquiler);
    }

    public Resolucion getResolucion() { return resolucion; }
    public void setResolucion(Resolucion r) {
        if (r == null) throw new IllegalArgumentException("Seleccione la resolucion.");
        this.resolucion = r;
    }

    public int getHorasAlquiler() { return horasAlquiler; }
    public void setHorasAlquiler(int h) {
        if (h < 1 || h > 72)
            throw new IllegalArgumentException("Las horas de alquiler deben estar entre 1 y 72.");
        this.horasAlquiler = h;
    }

    @Override public String getTipo() { return TIPO; }

    /** C2: base + cobro por hora + recargo por resolución. */
    @Override public double calcularCostoAlquiler() {
        return COSTO_BASE + horasAlquiler * COSTO_HORA + resolucion.getRecargo();
    }

    @Override public String generarFicha() {
        return "PEL " + getCodigo() + " | " + getTitulo() + " (" + getAnio() + ") | "
             + resolucion.getValor() + " - " + horasAlquiler + "h";
    }
}