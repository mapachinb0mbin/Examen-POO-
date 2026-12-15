package cl.duoc.zeppeli.controller;

import cl.duoc.zeppeli.dao.ServicioDAOMySQL;
import cl.duoc.zeppeli.model.ServicioEvento;
import cl.duoc.zeppeli.repository.ServicioRepository;
import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de la vista principal ({@code main.fxml}).
 * Gestiona el listado, filtrado en tiempo real y acciones CRUD sobre servicios.
 */
public class MainController {

    private static final Locale LOCALE_CL = new Locale("es", "CL");

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<ServicioEvento> tblServicios;

    @FXML
    private TableColumn<ServicioEvento, String> colCodigo;

    @FXML
    private TableColumn<ServicioEvento, String> colTipo;

    @FXML
    private TableColumn<ServicioEvento, String> colNombre;

    @FXML
    private TableColumn<ServicioEvento, String> colCliente;

    @FXML
    private TableColumn<ServicioEvento, String> colEstado;

    @FXML
    private TableColumn<ServicioEvento, Number> colTiempoPrep;

    @FXML
    private TableColumn<ServicioEvento, String> colValorFinal;

    @FXML
    private Label lblResumen;

    private final ServicioRepository repository;
    private final ObservableList<ServicioEvento> listaServicios = FXCollections.observableArrayList();
    private FilteredList<ServicioEvento> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(LOCALE_CL);

    public MainController() {
        this.repository = new ServicioRepository(new ServicioDAOMySQL());
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();
        cargarServicios();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoServicio()));
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().getEtiqueta()));
        colTiempoPrep.setCellValueFactory(
                cell -> new SimpleIntegerProperty(cell.getValue().obtenerTiempoPreparacionMinutos()));
        colValorFinal.setCellValueFactory(
                cell -> new SimpleStringProperty(formatoMoneda.format(cell.getValue().calcularPrecioFinal())));
    }

    private void configurarFiltroEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaServicios, p -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, nuevoValor) -> {
            String filtro = (nuevoValor == null) ? "" : nuevoValor.trim().toLowerCase();
            listaFiltrada.setPredicate(servicio -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return servicio.getCodigo().toLowerCase().contains(filtro)
                        || servicio.getCliente().getRut().toLowerCase().contains(filtro)
                        || servicio.getCliente().getNombreCompleto().toLowerCase().contains(filtro);
            });
            actualizarResumen();
        });

        SortedList<ServicioEvento> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tblServicios.comparatorProperty());
        tblServicios.setItems(listaOrdenada);
    }

    public void cargarServicios() {
        try {
            listaServicios.setAll(repository.listarTodos());
            actualizarResumen();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los servicios: " + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int visibles = (listaFiltrada != null) ? listaFiltrada.size() : listaServicios.size();
        lblResumen.setText("Mostrando " + visibles + " de " + listaServicios.size() + " servicio(s) registrados.");
    }

    @FXML
    private void handleNuevoServicio() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarServicio() {
        ServicioEvento seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida",
                    "Debe seleccionar un servicio de la tabla para poder editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminarServicio() {
        ServicioEvento seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida",
                    "Debe seleccionar un servicio de la tabla para poder eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar el servicio " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Evento: " + seleccionado.getNombre()
                + "\nCliente: " + seleccionado.getCliente().toString());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                if (repository.eliminar(seleccionado.getCodigo())) {
                    cargarServicios();
                } else {
                    mostrarAlerta(Alert.AlertType.WARNING, "Sin Cambios",
                            "No se encontró el servicio en la base de datos.");
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar",
                        "No se pudo eliminar el servicio: " + e.getMessage());
            }
        }
    }

    private void abrirFormulario(ServicioEvento servicioEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/zeppeli/formulario_servicio.fxml"));
            Parent root = loader.load();

            FormularioServicioController controller = loader.getController();
            controller.inicializar(repository, servicioEditar);

            Stage stage = new Stage();
            stage.setTitle(servicioEditar == null ? "Nuevo Servicio de Evento" : "Editar Servicio " + servicioEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblServicios.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();
            cargarServicios();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz",
                    "No se pudo abrir el formulario de servicio: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
