package cl.elprofecarreno.app.controller;

import cl.elprofecarreno.app.App;
import cl.elprofecarreno.app.controller.dto.*;
import cl.elprofecarreno.app.dao.*;
import cl.elprofecarreno.app.dao.entity.*;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import cl.elprofecarreno.app.util.ReglasNegocio;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HomeController {

    private final PeliculaDAO peliculaDAO = new PeliculaDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final ObservableList<PeliculaDTO> peliculas = FXCollections.observableArrayList();
    private FilteredList<PeliculaDTO> filtradas;
    private PeliculaDTO peliculaEditando;
    private boolean homeInicializada;
    private Label formularioActual;

    @FXML private StackPane rootPane;
    @FXML private VBox formRoot;

    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<PeliculaDTO> tblPeliculas;
    @FXML private TableColumn<PeliculaDTO, String> colCodigo;
    @FXML private TableColumn<PeliculaDTO, String> colTipo;
    @FXML private TableColumn<PeliculaDTO, String> colTitulo;
    @FXML private TableColumn<PeliculaDTO, String> colCliente;
    @FXML private TableColumn<PeliculaDTO, String> colEstado;
    @FXML private TableColumn<PeliculaDTO, String> colCosto;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblDescuentoInfo;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<Genero> cmbGenero;
    @FXML private ComboBox<EstadoPelicula> cmbEstado;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private TitledPane tpFisica;
    @FXML private ComboBox<FormatoDisco> cmbFormatoDisco;
    @FXML private ComboBox<EstadoConservacion> cmbEstadoConservacion;
    @FXML private TitledPane tpDigital;
    @FXML private ComboBox<Resolucion> cmbResolucion;
    @FXML private TextField txtHorasAlquiler;
    @FXML private Button btnGuardar;

    @FXML private void initialize() {
        if (tblPeliculas != null && !homeInicializada) {
            inicializarHome();
        }
        if (lblTitulo != null && lblTitulo != formularioActual) {
            formularioActual = lblTitulo;
            inicializarFormulario();
        }
    }

    private void inicializarHome() {
        homeInicializada = true;
        colCodigo .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo   .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getClienteNombre() + " (" + c.getValue().getClienteRut() + ")"));
        colEstado .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto  .setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().getCostoAlquiler())));

        // I2: color de fila por estado
        tblPeliculas.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(PeliculaDTO item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("row-disponible","row-reservada","row-en-alquiler","row-devuelta");
                if (!empty && item != null) {
                    switch (item.getEstado()) {
                        case "Disponible"  -> getStyleClass().add("row-disponible");
                        case "Reservada"   -> getStyleClass().add("row-reservada");
                        case "En alquiler" -> getStyleClass().add("row-en-alquiler");
                        case "Devuelta"    -> getStyleClass().add("row-devuelta");
                    }
                }
            }
        });

        // RF3 + I3
        filtradas = new FilteredList<>(peliculas, p -> true);
        tblPeliculas.setItems(filtradas);
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", PeliculaFisica.TIPO, PeliculaDigital.TIPO));
        cmbFiltroTipo.setValue("Todos");
        txtBusqueda.textProperty().addListener((o,a,b) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((o,a,b) -> aplicarFiltros());

        // R1: en "Devuelta" no se edita ni elimina
        var sel = tblPeliculas.getSelectionModel().selectedItemProperty();
        var bloqueado = Bindings.createBooleanBinding(
                () -> sel.get() != null && "Devuelta".equals(sel.get().getEstado()), sel);
        btnEditar.disableProperty().bind(sel.isNull().or(bloqueado));
        btnEliminar.disableProperty().bind(sel.isNull().or(bloqueado));
        btnAvanzar.disableProperty().bind(sel.isNull().or(bloqueado));

        recargar();
    }

    private void inicializarFormulario() {
        cmbTipo.getItems().setAll(PeliculaFisica.TIPO, PeliculaDigital.TIPO);
        cmbTipo.valueProperty().addListener((o, a, b) -> habilitarSecciones(b));
        cmbGenero.getItems().setAll(Genero.values());
        cmbFormatoDisco.getItems().setAll(FormatoDisco.values());
        cmbEstadoConservacion.getItems().setAll(EstadoConservacion.values());
        cmbResolucion.getItems().setAll(Resolucion.values());
        txtRut.focusedProperty().addListener((o, oldV, newV) -> {
            if (!newV) autocompletarCliente();
        });
    }

    private void aplicarFiltros() {
        String q = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        filtradas.setPredicate(p -> {
            if (tipo != null && !"Todos".equals(tipo) && !p.getTipo().equals(tipo)) return false;
            if (q.isEmpty()) return true;
            return p.getCodigo().toLowerCase().contains(q)
                || p.getClienteRut().toLowerCase().contains(q)
                || p.getClienteNombre().toLowerCase().contains(q);
        });
    }

    private void recargar() {
        try {
            List<Pelicula> todas = peliculaDAO.findAll();
            Map<Integer, Long> porCliente = todas.stream()
                    .collect(Collectors.groupingBy(p -> p.getCliente().getId(), Collectors.counting()));
            peliculas.setAll(todas.stream().map(p -> toDTO(p, porCliente)).toList());
            actualizarIndicadores();
            aplicarFiltros();
        } catch (DAOException e) {
            Throwable causa = e.getCause();
            String detalle = causa == null || causa.getMessage() == null
                    ? e.getMessage()
                    : e.getMessage() + ": " + causa.getMessage();
            alerta(Alert.AlertType.ERROR, "Base de datos", detalle);
        }
    }

    private PeliculaDTO toDTO(Pelicula p, Map<Integer, Long> porCliente) {
        long cantCliente = porCliente.getOrDefault(p.getCliente().getId(), 0L);
        boolean descuento = cantCliente >= ReglasNegocio.PELICULAS_PARA_DESCUENTO;
        double costo = p.calcularCostoAlquiler();
        if (descuento) costo *= (1 - ReglasNegocio.PORCENTAJE_DESCUENTO);

        PeliculaDTO base;
        if (p instanceof PeliculaFisica pf) {
            base = PeliculaFisicaDTO.builder()
                    .formatoDisco(pf.getFormatoDisco().getValor())
                    .estadoConservacion(pf.getEstadoConservacion().getValor())
                    .build();
        } else {
            PeliculaDigital pd = (PeliculaDigital) p;
            base = PeliculaDigitalDTO.builder()
                    .resolucion(pd.getResolucion().getValor())
                    .horasAlquiler(pd.getHorasAlquiler())
                    .build();
        }
        base.setId(p.getId());
        base.setCodigo(p.getCodigo());
        base.setTipo(p.getTipo());
        base.setTitulo(p.getTitulo());
        base.setAnio(p.getAnio());
        base.setDuracionMinutos(p.getDuracionMinutos());
        base.setGenero(p.getGenero().getValor());
        base.setEstado(p.getEstado().getEtiqueta());
        base.setClienteId(p.getCliente().getId());
        base.setClienteRut(p.getCliente().getRut());
        base.setClienteNombre(p.getCliente().getNombreCompleto());
        base.setClienteTelefono(p.getCliente().getTelefono());
        base.setCostoAlquiler(costo);
        base.setDescuentoAplicado(descuento);
        return base;
    }

    private void actualizarIndicadores() {
        // I4
        lblCantidad.setText("Peliculas: " + peliculas.size());
        double total = peliculas.stream().mapToDouble(PeliculaDTO::getCostoAlquiler).sum();
        lblTotal.setText(String.format("Total: $%,.0f", total));
        long conDesc = peliculas.stream().filter(PeliculaDTO::isDescuentoAplicado).count();
        lblDescuentoInfo.setText(conDesc == 0 ? ""
                : "(Descuento 10% aplicado a " + conDesc + " peliculas)");
    }

    @FXML private void abrirNuevo() { abrirFormulario(null); }

    @FXML private void abrirEditar() {
        PeliculaDTO sel = tblPeliculas.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.WARNING, "Editar", "Seleccione una pelicula."); return; }
        abrirFormulario(sel);
    }

    private void abrirFormulario(PeliculaDTO pelicula) {
        try {
            rootPane.getChildren().remove(formRoot);
            formRoot.setVisible(true);
            formRoot.setManaged(true);
            initFormulario(pelicula);

            Stage modal = new Stage();
            modal.initOwner(tblPeliculas.getScene().getWindow());
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setTitle(pelicula == null ? "Nueva pelicula" : "Editar pelicula " + pelicula.getCodigo());
            ScrollPane formScroll = new ScrollPane(formRoot);
            formScroll.setFitToWidth(true);
            formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            formScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            formScroll.getStyleClass().add("form-scroll-pane");
            Scene sc = new Scene(formScroll);
            sc.getStylesheets().add(App.class.getResource("/styles/styles.css").toExternalForm());
            modal.setScene(sc);
            if (pelicula == null) {
                modal.setHeight(960);
            }
            modal.showAndWait();
        } catch (Exception e) {
            alerta(Alert.AlertType.ERROR, "Formulario", "No se pudo abrir: " + e.getMessage());
        } finally {
            formRoot.setVisible(false);
            formRoot.setManaged(false);
            if (!rootPane.getChildren().contains(formRoot)) {
                rootPane.getChildren().add(formRoot);
            }
        }
    }

    private void initFormulario(PeliculaDTO pelicula) {
        this.peliculaEditando = pelicula;
        txtCodigo.setDisable(false);
        txtRut.setDisable(false);
        txtNombreCliente.setDisable(false);
        txtTelefono.setDisable(false);
        cmbTipo.setDisable(false);
        cmbEstado.setDisable(false);
        txtCodigo.clear();
        txtTitulo.clear();
        txtAnio.clear();
        txtDuracion.clear();
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtHorasAlquiler.clear();
        cmbTipo.setValue(null);
        cmbGenero.setValue(null);
        cmbEstado.getItems().clear();
        cmbFormatoDisco.setValue(null);
        cmbEstadoConservacion.setValue(null);
        cmbResolucion.setValue(null);

        if (pelicula == null) {
            lblTitulo.setText("Nueva pelicula");
            cmbEstado.getItems().setAll(EstadoPelicula.DISPONIBLE);
            cmbEstado.setValue(EstadoPelicula.DISPONIBLE);
            cmbEstado.setDisable(true);
            habilitarSecciones(null);
            return;
        }

        lblTitulo.setText("Editar pelicula " + pelicula.getCodigo());
        txtCodigo.setText(pelicula.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(pelicula.getTitulo());
        txtAnio.setText(String.valueOf(pelicula.getAnio()));
        txtDuracion.setText(String.valueOf(pelicula.getDuracionMinutos()));
        cmbGenero.setValue(Genero.fromValor(pelicula.getGenero()));
        txtRut.setText(pelicula.getClienteRut());
        txtNombreCliente.setText(pelicula.getClienteNombre());
        txtTelefono.setText(pelicula.getClienteTelefono());
        txtRut.setDisable(true);
        txtNombreCliente.setDisable(true);
        txtTelefono.setDisable(true);
        cmbTipo.setValue(pelicula.getTipo());
        cmbTipo.setDisable(true);

        EstadoPelicula actual = EstadoPelicula.fromEtiqueta(pelicula.getEstado());
        cmbEstado.getItems().setAll(actual);
        EstadoPelicula siguiente = actual.siguiente();
        if (siguiente != null) cmbEstado.getItems().setAll(actual, siguiente);
        cmbEstado.setValue(actual);

        if (pelicula instanceof PeliculaFisicaDTO pf) {
            cmbFormatoDisco.setValue(FormatoDisco.fromValor(pf.getFormatoDisco()));
            cmbEstadoConservacion.setValue(EstadoConservacion.fromValor(pf.getEstadoConservacion()));
        } else if (pelicula instanceof PeliculaDigitalDTO pd) {
            cmbResolucion.setValue(Resolucion.fromValor(pd.getResolucion()));
            txtHorasAlquiler.setText(String.valueOf(pd.getHorasAlquiler()));
        }
    }

    private void autocompletarCliente() {
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        if (rut.isEmpty()) return;
        try {
            clienteDAO.findByRut(rut).ifPresent(c -> {
                txtNombreCliente.setText(c.getNombreCompleto());
                txtTelefono.setText(c.getTelefono());
            });
        } catch (DAOException e) {
            alerta(Alert.AlertType.ERROR, "Cliente", e.getMessage());
        }
    }

    private void habilitarSecciones(String tipo) {
        boolean fisica = PeliculaFisica.TIPO.equals(tipo);
        boolean digital = PeliculaDigital.TIPO.equals(tipo);
        tpFisica.setDisable(!fisica);
        tpDigital.setDisable(!digital);
        if (!fisica) {
            cmbFormatoDisco.setValue(null);
            cmbEstadoConservacion.setValue(null);
        }
        if (!digital) {
            cmbResolucion.setValue(null);
            txtHorasAlquiler.clear();
        }
    }

    @FXML private void guardar() {
        try {
            String tipo = cmbTipo.getValue();
            String codigo = txtCodigo.getText().trim();
            String titulo = txtTitulo.getText().trim();
            int anio = parseInt(txtAnio.getText(), "anio");
            int duracion = parseInt(txtDuracion.getText(), "duracion");
            Genero genero = cmbGenero.getValue();
            if (genero == null) throw new IllegalArgumentException("Seleccione el genero.");

            String rut = txtRut.getText().trim();
            String nombreCliente = txtNombreCliente.getText().trim();
            String telefono = txtTelefono.getText().trim();
            Cliente cliente = clienteDAO.saveOrGet(new Cliente(rut, nombreCliente, telefono));

            Pelicula pelicula;
            if (PeliculaFisica.TIPO.equals(tipo)) {
                FormatoDisco formato = cmbFormatoDisco.getValue();
                EstadoConservacion conservacion = cmbEstadoConservacion.getValue();
                if (formato == null) throw new IllegalArgumentException("Seleccione el formato de disco.");
                if (conservacion == null) throw new IllegalArgumentException("Seleccione el estado de conservacion.");
                pelicula = new PeliculaFisica(codigo, titulo, anio, duracion, genero,
                        cliente, formato, conservacion);
            } else if (PeliculaDigital.TIPO.equals(tipo)) {
                Resolucion resolucion = cmbResolucion.getValue();
                if (resolucion == null) throw new IllegalArgumentException("Seleccione la resolucion.");
                int horas = parseInt(txtHorasAlquiler.getText(), "horas de alquiler");
                pelicula = new PeliculaDigital(codigo, titulo, anio, duracion, genero,
                        cliente, resolucion, horas);
            } else {
                throw new IllegalArgumentException("Seleccione el tipo de pelicula.");
            }

            if (peliculaEditando == null) {
                validarReglasAlta(pelicula, cliente.getId());
                peliculaDAO.save(pelicula);
            } else {
                pelicula.setId(peliculaEditando.getId());
                EstadoPelicula actual = EstadoPelicula.fromEtiqueta(peliculaEditando.getEstado());
                EstadoPelicula elegido = cmbEstado.getValue();
                if (elegido != actual && elegido != actual.siguiente()) {
                    throw new IllegalArgumentException("Solo puede avanzar al estado siguiente.");
                }
                pelicula.setEstado(elegido);
                peliculaDAO.update(pelicula);
            }

            recargar();
            ((Stage) btnGuardar.getScene().getWindow()).close();
        } catch (IllegalArgumentException e) {
            alerta(Alert.AlertType.WARNING, "Validacion", e.getMessage());
        } catch (DAOException e) {
            alerta(Alert.AlertType.ERROR, "Base de datos", e.getMessage());
        }
    }

    private void validarReglasAlta(Pelicula nueva, int idCliente) throws DAOException {
        if (peliculaDAO.countByCliente(idCliente) >= ReglasNegocio.MAX_PELICULAS_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "El cliente ya tiene " + ReglasNegocio.MAX_PELICULAS_POR_CLIENTE +
                    " peliculas registradas (limite R2).");
        }
        if (nueva instanceof PeliculaFisica &&
                peliculaDAO.countNoDevueltasByTipo(PeliculaFisica.TIPO)
                        >= ReglasNegocio.MAX_FISICAS_NO_DEVUELTAS) {
            throw new IllegalArgumentException(
                    "Capacidad maxima de peliculas fisicas no devueltas alcanzada (R3).");
        }
        if (nueva instanceof PeliculaDigital &&
                peliculaDAO.countNoDevueltasByTipo(PeliculaDigital.TIPO)
                        >= ReglasNegocio.MAX_DIGITALES_NO_DEVUELTAS) {
            throw new IllegalArgumentException(
                    "Capacidad maxima de peliculas digitales no devueltas alcanzada (R3).");
        }
        if (peliculaDAO.findByCodigo(nueva.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("El codigo " + nueva.getCodigo() + " ya existe.");
        }
    }

    private int parseInt(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El " + campo + " debe ser un entero.");
        }
    }

    @FXML private void cancelar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    @FXML private void eliminar() {
        PeliculaDTO sel = tblPeliculas.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                "Eliminar la pelicula \"" + sel.getCodigo() + " - " + sel.getTitulo() + "\"?",
                ButtonType.YES, ButtonType.NO);
        c.setTitle("Eliminar"); c.setHeaderText(null);
        if (c.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try { peliculaDAO.delete(sel.getId()); recargar(); }
        catch (DAOException e) { alerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage()); }
    }

    /** R1: avance solo al siguiente estado. */
    @FXML private void avanzarEstado() {
        PeliculaDTO sel = tblPeliculas.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            Pelicula p = peliculaDAO.findById(sel.getId())
                    .orElseThrow(() -> new DAOException("Pelicula no encontrada."));
            EstadoPelicula sig = p.getEstado().siguiente();
            if (sig == null) {
                alerta(Alert.AlertType.WARNING, "Estado", "La pelicula ya esta en el estado final.");
                return;
            }
            p.setEstado(sig);
            peliculaDAO.update(p);
            recargar();
        } catch (DAOException | IllegalArgumentException e) {
            alerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    public void recargarDesdeFormulario() { recargar(); }

    private void alerta(Alert.AlertType t, String titulo, String msg) {
        Alert a = new Alert(t, msg, ButtonType.OK);
        a.setTitle(titulo); a.setHeaderText(null); a.showAndWait();
    }
}