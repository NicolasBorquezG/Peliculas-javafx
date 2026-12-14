package cl.elprofecarreno.app.dao.entity;

public abstract class Pelicula implements Etiquetable {
    private int id;
    private String codigo;
    private String titulo;
    private int anio;
    private int duracionMinutos;
    private Genero genero;
    private EstadoPelicula estado;
    private Cliente cliente;

    protected Pelicula(String codigo, String titulo, int anio, int duracionMinutos,
                       Genero genero, Cliente cliente) {
        setCodigo(codigo);
        setTitulo(titulo);
        setAnio(anio);
        setDuracionMinutos(duracionMinutos);
        setGenero(genero);
        setCliente(cliente);
        this.estado = EstadoPelicula.DISPONIBLE; // C6
    }

    public int getId() { return id; }
    public void setId(int id) { if (id < 0) throw new IllegalArgumentException("ID negativo."); this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String c) {
        if (c == null || !c.matches("^PEL\\d{4}$"))
            throw new IllegalArgumentException("Codigo invalido. Formato esperado: PEL0001");
        this.codigo = c;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String t) {
        if (t == null || t.isBlank()) throw new IllegalArgumentException("El titulo es obligatorio.");
        if (t.length() > 150) throw new IllegalArgumentException("El titulo no puede superar 150 caracteres.");
        this.titulo = t.trim();
    }

    public int getAnio() { return anio; }
    public void setAnio(int a) {
        if (a < 1900 || a > 2100) throw new IllegalArgumentException("El anio debe estar entre 1900 y 2100.");
        this.anio = a;
    }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int d) {
        if (d < 1 || d > 300) throw new IllegalArgumentException("La duracion debe estar entre 1 y 300 minutos.");
        this.duracionMinutos = d;
    }

    public Genero getGenero() { return genero; }
    public void setGenero(Genero g) {
        if (g == null) throw new IllegalArgumentException("Seleccione el genero.");
        this.genero = g;
    }

    public EstadoPelicula getEstado() { return estado; }
    public void setEstado(EstadoPelicula e) {
        if (e == null) throw new IllegalArgumentException("El estado es obligatorio.");
        this.estado = e;
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente c) {
        if (c == null) throw new IllegalArgumentException("El cliente es obligatorio.");
        this.cliente = c;
    }

    public abstract String getTipo();                          // "Fisica" | "Digital"
    public abstract double calcularCostoAlquiler();            // C2

    @Override public String toString() { return codigo + " - " + titulo; }
}