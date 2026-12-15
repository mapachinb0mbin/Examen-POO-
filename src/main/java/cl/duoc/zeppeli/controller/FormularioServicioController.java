package cl.duoc.zeppeli.controller;

import cl.duoc.zeppeli.exception.ValidacionException;
import cl.duoc.zeppeli.model.CajaCatering;
import cl.duoc.zeppeli.model.Cliente;
import cl.duoc.zeppeli.model.CoffeeBreak;
import cl.duoc.zeppeli.model.EstadoServicio;
import cl.duoc.zeppeli.model.ServicioEvento;
import cl.duoc.zeppeli.repository.ServicioRepository;
import java.sql.SQLException;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador del formulario secundario dinámico para crear y editar servicios de evento.
 */
public class FormularioServicioController {

    private static final String TIPO_COFFEE_BREAK = "Coffee Break";
    private static final String TIPO_CAJA_CATERING = "Caja Catering";

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cmbTipoServicio;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtCantidad;

    @FXML
    private ComboBox<EstadoServicio> cmbEstado;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private VBox paneCoffeeBreak;

    @FXML
    private TextField txtAsistentes;

    @FXML
    private ComboBox<String> cmbTipoCafe;

    @FXML
    private ComboBox<String> cmbModalidadMontaje;

    @FXML
    private VBox paneCajaCatering;

    @FXML
    private ComboBox<String> cmbVariedadSurtido;

    @FXML
    private ComboBox<String> cmbTipoEmpaque;

    private ServicioRepository repository;
    private ServicioEvento servicioEditar;

    @FXML
    public void initialize() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList(TIPO_COFFEE_BREAK, TIPO_CAJA_CATERING));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoServicio.values()));
        cmbTipoCafe.setItems(FXCollections.observableArrayList(CoffeeBreak.CAFES_VALIDOS));
        cmbModalidadMontaje.setItems(FXCollections.observableArrayList(CoffeeBreak.MODALIDADES_VALIDAS));
        cmbVariedadSurtido.setItems(FXCollections.observableArrayList(CajaCatering.VARIEDADES_VALIDAS));
        cmbTipoEmpaque.setItems(FXCollections.observableArrayList(CajaCatering.EMPAQUES_VALIDOS));

        cmbTipoServicio.valueProperty().addListener((obs, anterior, nuevo) -> actualizarPanelesPorTipo(nuevo));
        cmbTipoServicio.setValue(TIPO_COFFEE_BREAK);
        cmbEstado.setValue(EstadoServicio.SOLICITADO);
    }

    /**
     * Inicializa el formulario con el repositorio y, opcionalmente, el servicio a editar.
     */
    public void inicializar(ServicioRepository repository, ServicioEvento servicioEditar) {
        this.repository = repository;
        this.servicioEditar = servicioEditar;
        cargarClientes(null);

        if (servicioEditar != null) {
            cargarDatosEdicion(servicioEditar);
        }
    }

    private void cargarDatosEdicion(ServicioEvento servicio) {
        lblTituloFormulario.setText("Editar Servicio " + servicio.getCodigo());
        txtCodigo.setText(servicio.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipoServicio.setDisable(true);

        txtNombre.setText(servicio.getNombre());
        txtCantidad.setText(String.valueOf(servicio.getCantidad()));
        cmbEstado.setValue(servicio.getEstado());
        seleccionarClientePorRut(servicio.getCliente().getRut());

        if (servicio instanceof CoffeeBreak cb) {
            cmbTipoServicio.setValue(TIPO_COFFEE_BREAK);
            txtAsistentes.setText(String.valueOf(cb.getAsistentes()));
            cmbTipoCafe.setValue(cb.getTipoCafe());
            cmbModalidadMontaje.setValue(cb.getModalidadMontaje());
        } else if (servicio instanceof CajaCatering cc) {
            cmbTipoServicio.setValue(TIPO_CAJA_CATERING);
            cmbVariedadSurtido.setValue(cc.getVariedadSurtido());
            cmbTipoEmpaque.setValue(cc.getTipoEmpaque());
        }
    }

    private void actualizarPanelesPorTipo(String tipoSeleccionado) {
        boolean esCoffeeBreak = TIPO_COFFEE_BREAK.equals(tipoSeleccionado);

        paneCoffeeBreak.setDisable(!esCoffeeBreak);
        paneCajaCatering.setDisable(esCoffeeBreak);

        if (esCoffeeBreak) {
            cmbVariedadSurtido.setValue(null);
            cmbTipoEmpaque.setValue(null);
        } else {
            txtAsistentes.clear();
            cmbTipoCafe.setValue(null);
            cmbModalidadMontaje.setValue(null);
        }
    }

    private void cargarClientes(String rutASeleccionar) {
        if (repository == null) {
            return;
        }
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
            if (rutASeleccionar != null) {
                seleccionarClientePorRut(rutASeleccionar);
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void seleccionarClientePorRut(String rut) {
        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getRut().equalsIgnoreCase(rut)) {
                cmbCliente.setValue(cliente);
                break;
            }
        }
    }

    @FXML
    private void handleNuevoCliente() {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle("Registrar Nuevo Cliente");
        dialog.setHeaderText("Ingrese los datos del cliente (sin perder el formulario actual)");

        ButtonType btnGuardarCliente = new ButtonType("Registrar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardarCliente, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 12345678-K");
        TextField txtNombreCliente = new TextField();
        txtNombreCliente.setPromptText("Mínimo 3 caracteres");
        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("9 dígitos numéricos");
        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("nombre@dominio.cl");

        grid.add(new Label("RUT:"), 0, 0);
        grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre completo:"), 0, 1);
        grid.add(txtNombreCliente, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2);
        grid.add(txtTelefono, 1, 2);
        grid.add(new Label("Correo:"), 0, 3);
        grid.add(txtCorreo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(buttonType -> {
            if (buttonType != btnGuardarCliente) {
                return null;
            }
            try {
                Cliente nuevo = new Cliente(
                        txtRut.getText(),
                        txtNombreCliente.getText(),
                        txtTelefono.getText(),
                        txtCorreo.getText());
                repository.insertarCliente(nuevo);
                return nuevo;
            } catch (ValidacionException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación de Cliente", e.getMessage());
                return null;
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Registrar Cliente",
                        "No se pudo guardar el cliente: " + e.getMessage());
                return null;
            }
        });

        Optional<Cliente> resultado = dialog.showAndWait();
        resultado.ifPresent(cliente -> cargarClientes(cliente.getRut()));
    }

    @FXML
    private void handleGuardar() {
        try {
            int cantidad = parsearEntero(txtCantidad.getText(), "cantidad");
            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();
            EstadoServicio estado = cmbEstado.getValue();
            Cliente cliente = cmbCliente.getValue();
            String tipo = cmbTipoServicio.getValue();

            ServicioEvento servicio;
            if (TIPO_COFFEE_BREAK.equals(tipo)) {
                int asistentes = parsearEntero(txtAsistentes.getText(), "asistentes");
                servicio = new CoffeeBreak(
                        codigo, nombre, cantidad, estado, cliente,
                        asistentes, cmbTipoCafe.getValue(), cmbModalidadMontaje.getValue());
            } else {
                servicio = new CajaCatering(
                        codigo, nombre, cantidad, estado, cliente,
                        cmbVariedadSurtido.getValue(), cmbTipoEmpaque.getValue());
            }

            if (servicioEditar == null) {
                repository.insertar(servicio);
            } else {
                repository.actualizar(servicio);
            }

            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo guardar el servicio: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private int parsearEntero(String texto, String nombreCampo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo " + nombreCampo + " es obligatorio y debe ser numérico.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser un número entero válido.");
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
