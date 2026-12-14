package com.lassocias.controller;

import com.lassocias.model.Cerveza;
import com.lassocias.model.Destilado;
import com.lassocias.model.Licor;
import com.lassocias.model.Proveedor;
import com.lassocias.model.Vino;
import com.lassocias.repository.LicorRepository;
import com.lassocias.repository.ProveedorRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LicorFormController {
    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtMarca;
    @FXML
    private TextField txtVolumen;
    @FXML
    private TextField txtGrado;
    @FXML
    private TextField txtCostoBase;
    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private VBox paneCerveza;
    @FXML
    private ComboBox<String> cmbEstilo;
    @FXML
    private ComboBox<String> cmbFormato;

    @FXML
    private VBox paneVino;
    @FXML
    private ComboBox<String> cmbCepa;
    @FXML
    private TextField txtAnioCosecha;
    @FXML
    private ComboBox<String> cmbCrianza;

    @FXML
    private VBox paneDestilado;
    @FXML
    private ComboBox<String> cmbCategoria;
    @FXML
    private TextField txtAniosAnejamiento;

    @FXML
    private ComboBox<Proveedor> cmbProveedor;
    @FXML
    private CheckBox chkProveedorNuevo;
    @FXML
    private VBox paneProveedorNuevo;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombreEmpresa;
    @FXML
    private TextField txtTelefono;

    @FXML
    private Label lblError;

    private LicorRepository licorRepository;
    private ProveedorRepository proveedorRepository;
    private Licor original;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(Cerveza.TIPO, Vino.TIPO, Destilado.TIPO));
        cmbEstado.setItems(FXCollections.observableArrayList(Licor.ESTADOS));
        cmbEstilo.setItems(FXCollections.observableArrayList(Cerveza.ESTILOS));
        cmbFormato.setItems(FXCollections.observableArrayList(Cerveza.FORMATOS));
        cmbCepa.setItems(FXCollections.observableArrayList(Vino.CEPAS));
        cmbCrianza.setItems(FXCollections.observableArrayList(Vino.CRIANZAS));
        cmbCategoria.setItems(FXCollections.observableArrayList(Destilado.CATEGORIAS));

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> habilitarDatosPropios(nuevo));
        habilitarDatosPropios(null);

        chkProveedorNuevo.selectedProperty().addListener((observable, anterior, marcado) -> {
            paneProveedorNuevo.setDisable(!marcado);
            cmbProveedor.setDisable(marcado);
        });
        paneProveedorNuevo.setDisable(true);

        cmbEstado.setValue(Licor.ESTADOS[0]);
        cmbEstado.setDisable(true);
    }

    public void configurar(LicorRepository licorRepository, ProveedorRepository proveedorRepository, Licor aEditar) {
        this.licorRepository = licorRepository;
        this.proveedorRepository = proveedorRepository;
        this.original = aEditar;
        cmbProveedor.setItems(FXCollections.observableArrayList(proveedorRepository.obtenerTodos()));
        if (aEditar != null) {
            cargarDatosParaEdicion(aEditar);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void habilitarDatosPropios(String tipo) {
        paneCerveza.setDisable(!Cerveza.TIPO.equals(tipo));
        paneVino.setDisable(!Vino.TIPO.equals(tipo));
        paneDestilado.setDisable(!Destilado.TIPO.equals(tipo));
    }

    private void cargarDatosParaEdicion(Licor licor) {
        lblTitulo.setText("Editar licor " + licor.getCodigo());
        cmbTipo.setValue(licor.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(licor.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(licor.getNombre());
        txtMarca.setText(licor.getMarca());
        txtVolumen.setText(String.valueOf(licor.getVolumenMl()));
        txtGrado.setText(String.valueOf(licor.getGradoAlcoholico()).replace('.', ','));
        txtCostoBase.setText(String.valueOf(licor.getCostoBase()));
        cmbEstado.setDisable(false);
        cmbEstado.setValue(licor.getEstado());
        cmbProveedor.setValue(licor.getProveedor());

        if (licor instanceof Cerveza cerveza) {
            cmbEstilo.setValue(cerveza.getEstilo());
            cmbFormato.setValue(cerveza.getFormato());
        } else if (licor instanceof Vino vino) {
            cmbCepa.setValue(vino.getCepa());
            txtAnioCosecha.setText(String.valueOf(vino.getAnioCosecha()));
            cmbCrianza.setValue(vino.getCrianza());
        } else if (licor instanceof Destilado destilado) {
            cmbCategoria.setValue(destilado.getCategoria());
            txtAniosAnejamiento.setText(String.valueOf(destilado.getAniosAnejamiento()));
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            Licor licor = construirLicor();
            licorRepository.validarReglas(licor, original);
            if (chkProveedorNuevo.isSelected()) {
                proveedorRepository.insertar(licor.getProveedor());
                cmbProveedor.setItems(FXCollections.observableArrayList(proveedorRepository.obtenerTodos()));
                cmbProveedor.setValue(licor.getProveedor());
                chkProveedorNuevo.setSelected(false);
            }
            if (original == null) {
                licorRepository.insertar(licor);
            } else {
                licorRepository.actualizar(original, licor);
            }
            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (SQLException e) {
            lblError.setText("No se pudo guardar en la base de datos. " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) lblError.getScene().getWindow()).close();
    }

    private Licor construirLicor() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: seleccione una opción de la lista.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        int volumen = leerEntero(txtVolumen, "Volumen (ml)");
        double grado = leerDecimal(txtGrado, "Grado alcohólico");
        int costoBase = leerEntero(txtCostoBase, "Costo base ($)");
        String estado = cmbEstado.getValue();

        if (tipo.equals(Cerveza.TIPO)) {
            Proveedor proveedor = obtenerProveedor();
            return new Cerveza(codigo, nombre, marca, volumen, grado, costoBase, estado, proveedor,
                    cmbEstilo.getValue(), cmbFormato.getValue());
        }
        if (tipo.equals(Vino.TIPO)) {
            int anioCosecha = leerEntero(txtAnioCosecha, "Año de cosecha");
            Proveedor proveedor = obtenerProveedor();
            return new Vino(codigo, nombre, marca, volumen, grado, costoBase, estado, proveedor,
                    cmbCepa.getValue(), anioCosecha, cmbCrianza.getValue());
        }
        int aniosAnejamiento = leerEntero(txtAniosAnejamiento, "Años de añejamiento");
        Proveedor proveedor = obtenerProveedor();
        return new Destilado(codigo, nombre, marca, volumen, grado, costoBase, estado, proveedor,
                cmbCategoria.getValue(), aniosAnejamiento);
    }

    private int leerEntero(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + ": es obligatorio, no puede quedar vacío.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + ": debe ser un número entero, sin puntos ni letras.");
        }
    }

    private double leerDecimal(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + ": es obligatorio, no puede quedar vacío.");
        }
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if ((c < '0' || c > '9') && c != '.') {
                throw new IllegalArgumentException(nombre + ": debe ser un número, por ejemplo 4,5.");
            }
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + ": debe ser un número, por ejemplo 4,5.");
        }
    }

    private Proveedor obtenerProveedor() {
        if (chkProveedorNuevo.isSelected()) {
            return new Proveedor(txtRut.getText(), txtNombreEmpresa.getText(), txtTelefono.getText());
        }
        if (cmbProveedor.getValue() == null) {
            throw new IllegalArgumentException("Proveedor: seleccione un proveedor de la lista o marque «Registrar proveedor nuevo».");
        }
        return cmbProveedor.getValue();
    }
}
