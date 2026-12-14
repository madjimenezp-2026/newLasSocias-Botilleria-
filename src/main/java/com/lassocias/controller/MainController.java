package com.lassocias.controller;

import com.lassocias.model.Licor;
import com.lassocias.model.Refrigerable;
import com.lassocias.repository.LicorRepository;
import com.lassocias.repository.ProveedorRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    private static final String RUTA_FORMULARIO = "/com/lassocias/view/licor-form-view.fxml";
    private static final String RUTA_ESTILOS = "/com/lassocias/view/estilos.css";

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Licor> tablaLicores;
    @FXML
    private TableColumn<Licor, String> colCodigo;
    @FXML
    private TableColumn<Licor, String> colTipo;
    @FXML
    private TableColumn<Licor, String> colNombre;
    @FXML
    private TableColumn<Licor, String> colMarca;
    @FXML
    private TableColumn<Licor, String> colDetalle;
    @FXML
    private TableColumn<Licor, String> colProveedor;
    @FXML
    private TableColumn<Licor, String> colEstado;
    @FXML
    private TableColumn<Licor, String> colPrecio;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnTemperatura;
    @FXML
    private Label lblResumen;
    @FXML
    private Label lblMensaje;

    private final ObservableList<Licor> datos = FXCollections.observableArrayList();
    private LicorRepository licorRepository;
    private ProveedorRepository proveedorRepository;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTipo()));
        colNombre.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getNombre()));
        colMarca.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getMarca()));
        colDetalle.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDetalle()));
        colProveedor.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getProveedor().toString()));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colPrecio.setCellValueFactory(fila -> new SimpleStringProperty(
                formatearPesos(licorRepository.calcularPrecioFinal(fila.getValue()))));

        tablaLicores.setItems(datos);
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrarTabla(nuevo));

        btnEditar.disableProperty().bind(tablaLicores.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaLicores.getSelectionModel().selectedItemProperty().isNull());
        btnTemperatura.disableProperty().bind(tablaLicores.getSelectionModel().selectedItemProperty().isNull());
        tablaLicores.setPlaceholder(new Label("No hay licores que mostrar."));
    }

    public void setRepositorios(LicorRepository licorRepository, ProveedorRepository proveedorRepository) {
        this.licorRepository = licorRepository;
        this.proveedorRepository = proveedorRepository;
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            licorRepository.cargar();
            proveedorRepository.cargar();
            refrescarTabla();
            mostrarMensaje("Datos cargados desde la base de datos.", false);
        } catch (SQLException e) {
            mostrarMensaje("No se pudo leer la base de datos. ¿Está encendido Docker? " + e.getMessage(), true);
        } catch (IllegalArgumentException e) {
            mostrarMensaje("Hay datos inválidos en la base de datos. " + e.getMessage(), true);
        }
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Licor seleccionado = tablaLicores.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un licor de la tabla para editarlo.", true);
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Licor seleccionado = tablaLicores.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un licor de la tabla para eliminarlo.", true);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el licor " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(seleccionado.getNombre() + ", del proveedor "
                + seleccionado.getProveedor().getNombre() + ". Esta acción no se puede deshacer.");
        aplicarEstilos(confirmacion.getDialogPane());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                licorRepository.eliminar(seleccionado);
                refrescarTabla();
                mostrarMensaje("Licor " + seleccionado.getCodigo() + " eliminado.", false);
            } catch (SQLException e) {
                mostrarMensaje("No se pudo eliminar: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void onTemperatura() {
        Licor seleccionado = tablaLicores.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un licor de la tabla para ver su temperatura de servicio.", true);
            return;
        }
        Alert aviso = new Alert(Alert.AlertType.INFORMATION);
        aviso.setTitle("Temperatura de servicio");
        aviso.setHeaderText(seleccionado.getTipo() + " " + seleccionado.getCodigo());
        if (seleccionado instanceof Refrigerable refrigerable) {
            aviso.setContentText("Se recomienda servir a " + refrigerable.getTemperaturaServicio() + " °C.");
        } else {
            aviso.setContentText("Este tipo de licor no es refrigerable: no tiene temperatura de servicio recomendada.");
        }
        aplicarEstilos(aviso.getDialogPane());
        aviso.showAndWait();
    }

    private void abrirFormulario(Licor aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_FORMULARIO));
            Parent raiz = loader.load();
            LicorFormController formulario = loader.getController();
            formulario.configurar(licorRepository, proveedorRepository, aEditar);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaLicores.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Registrar licor" : "Editar licor " + aEditar.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(RUTA_ESTILOS).toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarMensaje(aEditar == null ? "Licor registrado correctamente." : "Licor actualizado correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage(), true);
        }
    }

    private void refrescarTabla() {
        filtrarTabla(txtBuscar.getText());
        tablaLicores.refresh();
        List<Licor> todos = licorRepository.obtenerTodos();
        int enExhibicion = 0;
        for (Licor licor : todos) {
            if (licor.getEstado().equals(Licor.ESTADO_EN_EXHIBICION)) {
                enExhibicion++;
            }
        }
        lblResumen.setText(todos.size() + " licores en el inventario - " + enExhibicion + " en exhibición");
    }

    private void filtrarTabla(String texto) {
        List<Licor> coincidencias = new ArrayList<>();
        for (Licor licor : licorRepository.obtenerTodos()) {
            if (licor.coincideCon(texto)) {
                coincidencias.add(licor);
            }
        }
        datos.setAll(coincidencias);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        lblMensaje.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
    }

    private void aplicarEstilos(DialogPane panel) {
        panel.getStylesheets().add(getClass().getResource(RUTA_ESTILOS).toExternalForm());
    }

    private String formatearPesos(int valor) {
        return "$" + String.format(Locale.US, "%,d", valor).replace(',', '.');
    }
}
