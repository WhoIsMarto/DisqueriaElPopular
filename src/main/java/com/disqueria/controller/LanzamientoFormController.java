package com.disqueria.controller;

import com.disqueria.model.CD;
import com.disqueria.model.Cliente;
import com.disqueria.model.FormatoDigital;
import com.disqueria.model.LanzamientoMusical;
import com.disqueria.model.Revisable;
import com.disqueria.model.Vinilo;
import com.disqueria.repository.ClienteRepository;
import com.disqueria.repository.LanzamientoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LanzamientoFormController {
    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtTitulo;
    @FXML
    private TextField txtArtista;
    @FXML
    private TextField txtAnio;
    @FXML
    private TextField txtUnidades;
    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private VBox paneVinilo;
    @FXML
    private TextField txtGramaje;
    @FXML
    private ComboBox<Integer> cmbVelocidad;

    @FXML
    private VBox paneCd;
    @FXML
    private ComboBox<String> cmbEstuche;
    @FXML
    private TextField txtDiscos;

    @FXML
    private VBox paneDigital;
    @FXML
    private ComboBox<String> cmbCalidad;
    @FXML
    private TextField txtDias;

    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private CheckBox chkClienteNuevo;
    @FXML
    private VBox paneClienteNuevo;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;

    @FXML
    private Label lblError;

    private LanzamientoRepository lanzamientoRepository;
    private ClienteRepository clienteRepository;
    private LanzamientoMusical original;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(Vinilo.TIPO, CD.TIPO, FormatoDigital.TIPO));
        cmbEstado.setItems(FXCollections.observableArrayList(LanzamientoMusical.ESTADOS));
        cmbVelocidad.setItems(FXCollections.observableArrayList(Vinilo.VELOCIDADES));
        cmbEstuche.setItems(FXCollections.observableArrayList(CD.ESTUCHES));
        cmbCalidad.setItems(FXCollections.observableArrayList(FormatoDigital.CALIDADES));

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> habilitarDatosPropios(nuevo));
        habilitarDatosPropios(null);

        chkClienteNuevo.selectedProperty().addListener((observable, anterior, marcado) -> {
            paneClienteNuevo.setDisable(!marcado);
            cmbCliente.setDisable(marcado);
        });
        paneClienteNuevo.setDisable(true);

        cmbEstado.setValue(LanzamientoMusical.ESTADOS[0]);
        cmbEstado.setDisable(true);
    }

    public void configurar(LanzamientoRepository lanzamientoRepository, ClienteRepository clienteRepository,
                           LanzamientoMusical aEditar) {
        this.lanzamientoRepository = lanzamientoRepository;
        this.clienteRepository = clienteRepository;
        this.original = aEditar;
        cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
        if (aEditar != null) {
            cargarDatosParaEdicion(aEditar);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void habilitarDatosPropios(String tipo) {
        paneVinilo.setDisable(!Vinilo.TIPO.equals(tipo));
        paneCd.setDisable(!CD.TIPO.equals(tipo));
        paneDigital.setDisable(!FormatoDigital.TIPO.equals(tipo));
    }

    private void cargarDatosParaEdicion(LanzamientoMusical lanzamiento) {
        lblTitulo.setText("Editar lanzamiento " + lanzamiento.getCodigo());
        cmbTipo.setValue(lanzamiento.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(lanzamiento.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(lanzamiento.getTitulo());
        txtArtista.setText(lanzamiento.getArtista());
        txtAnio.setText(String.valueOf(lanzamiento.getAnioEdicion()));
        txtUnidades.setText(String.valueOf(lanzamiento.getUnidades()));
        cmbEstado.setDisable(false);
        cmbEstado.setValue(lanzamiento.getEstado());
        cmbCliente.setValue(lanzamiento.getCliente());

        if (lanzamiento instanceof Vinilo vinilo) {
            txtGramaje.setText(String.valueOf(vinilo.getGramaje()));
            cmbVelocidad.setValue(vinilo.getVelocidadRpm());
        } else if (lanzamiento instanceof CD cd) {
            cmbEstuche.setValue(cd.getEstuche());
            txtDiscos.setText(String.valueOf(cd.getCantidadDiscos()));
        } else if (lanzamiento instanceof FormatoDigital digital) {
            cmbCalidad.setValue(digital.getCalidad());
            txtDias.setText(String.valueOf(digital.getDiasLicencia()));
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            LanzamientoMusical lanzamiento = construirLanzamiento();
            lanzamientoRepository.validarReglas(lanzamiento, original);
            if (chkClienteNuevo.isSelected()) {
                clienteRepository.insertar(lanzamiento.getCliente());
                cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
                cmbCliente.setValue(lanzamiento.getCliente());
                chkClienteNuevo.setSelected(false);
            }
            if (original == null) {
                lanzamientoRepository.insertar(lanzamiento);
            } else {
                lanzamientoRepository.actualizar(original, lanzamiento);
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

    private LanzamientoMusical construirLanzamiento() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: seleccione una opción de la lista.");
        }
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String artista = txtArtista.getText();
        int anio = leerEntero(txtAnio, "Año de edición");
        int unidades = leerEntero(txtUnidades, "Unidades o licencias disponibles");
        String estado = cmbEstado.getValue();

        if (tipo.equals(Vinilo.TIPO)) {
            int gramaje = leerEntero(txtGramaje, "Gramaje");
            int velocidad = leerVelocidad();
            Cliente cliente = obtenerCliente();
            return new Vinilo(codigo, titulo, artista, anio, unidades, estado, cliente, gramaje, velocidad,
                    detalleRevisionOriginal());
        }
        if (tipo.equals(CD.TIPO)) {
            int discos = leerEntero(txtDiscos, "Cantidad de discos");
            Cliente cliente = obtenerCliente();
            return new CD(codigo, titulo, artista, anio, unidades, estado, cliente, cmbEstuche.getValue(), discos,
                    detalleRevisionOriginal());
        }
        int dias = leerEntero(txtDias, "Días de licencia");
        Cliente cliente = obtenerCliente();
        return new FormatoDigital(codigo, titulo, artista, anio, unidades, estado, cliente,
                cmbCalidad.getValue(), dias);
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

    private int leerVelocidad() {
        if (cmbVelocidad.getValue() == null) {
            throw new IllegalArgumentException("Velocidad de reproducción: seleccione 33, 45 o 78 RPM.");
        }
        return cmbVelocidad.getValue();
    }

    private String detalleRevisionOriginal() {
        if (original instanceof Revisable revisable) {
            return revisable.getDetalleRevision();
        }
        return null;
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        if (cmbCliente.getValue() == null) {
            throw new IllegalArgumentException("Cliente: seleccione un cliente de la lista o marque «Registrar cliente nuevo».");
        }
        return cmbCliente.getValue();
    }
}
