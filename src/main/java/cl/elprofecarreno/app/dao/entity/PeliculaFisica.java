package cl.elprofecarreno.app.dao.entity;

public class PeliculaFisica extends Pelicula {
    public static final String TIPO = "Fisica";
    private FormatoDisco formatoDisco;
    private EstadoConservacion estadoConservacion;

    public PeliculaFisica(String codigo, String titulo, int anio, int duracionMinutos,
                          Genero genero, Cliente cliente,
                          FormatoDisco formatoDisco, EstadoConservacion estadoConservacion) {
        super(codigo, titulo, anio, duracionMinutos, genero, cliente);
        setFormatoDisco(formatoDisco);
        setEstadoConservacion(estadoConservacion);
    }

    public FormatoDisco getFormatoDisco() { return formatoDisco; }
    public void setFormatoDisco(FormatoDisco f) {
        if (f == null) throw new IllegalArgumentException("Seleccione el formato de disco.");
        this.formatoDisco = f;
    }

    public EstadoConservacion getEstadoConservacion() { return estadoConservacion; }
    public void setEstadoConservacion(EstadoConservacion e) {
        if (e == null) throw new IllegalArgumentException("Seleccione el estado de conservacion.");
        this.estadoConservacion = e;
    }

    @Override public String getTipo() { return TIPO; }

    /** C2: base según formato + ajuste por estado de conservación. */
    @Override public double calcularCostoAlquiler() {
        return formatoDisco.getBase() + estadoConservacion.getAjuste();
    }

    @Override public String generarFicha() {
        return "PEL " + getCodigo() + " | " + getTitulo() + " (" + getAnio() + ") | "
             + formatoDisco.getValor() + " - " + estadoConservacion.getValor();
    }
}