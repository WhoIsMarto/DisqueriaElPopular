package com.disqueria.controller;

import com.disqueria.model.LanzamientoMusical;
import com.disqueria.model.Revisable;
import com.disqueria.repository.ClienteRepository;
import com.disqueria.repository.LanzamientoRepository;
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
import javafx.scene.control.TextInputDialog;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {
    private static final String RUTA_FORMULARIO = "/com/disqueria/view/lanzamiento-form-view.fxml";
    private static final String RUTA_ESTILOS = "/com/disqueria/view/estilos.css";

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<LanzamientoMusical> tablaLanzamientos;
    @FXML
    private TableColumn<LanzamientoMusical, String> colCodigo;
    @FXML
    private TableColumn<LanzamientoMusical, String> colTipo;
    @FXML
    private TableColumn<LanzamientoMusical, String> colTitulo;
    @FXML
    private TableColumn<LanzamientoMusical, String> colArtista;
    @FXML
    private TableColumn<LanzamientoMusical, String> colDetalle;
    @FXML
    private TableColumn<LanzamientoMusical, String> colCliente;
    @FXML
    private TableColumn<LanzamientoMusical, String> colEstado;
    @FXML
    private TableColumn<LanzamientoMusical, String> colCosto;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnDanio;
    @FXML
    private Button btnRevision;
    @FXML
    private Label lblResumen;
    @FXML
    private Label lblMensaje;

    private final ObservableList<LanzamientoMusical> datos = FXCollections.observableArrayList();
    private LanzamientoRepository lanzamientoRepository;
    private ClienteRepository clienteRepository;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTipo()));
        colTitulo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTitulo()));
        colArtista.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getArtista()));
        colDetalle.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDetalle()));
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colCosto.setCellValueFactory(fila -> new SimpleStringProperty(textoCosto(fila.getValue())));

        tablaLanzamientos.setItems(datos);
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrarTabla(nuevo));

        btnEditar.disableProperty().bind(tablaLanzamientos.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaLanzamientos.getSelectionModel().selectedItemProperty().isNull());
        tablaLanzamientos.getSelectionModel().selectedItemProperty().addListener((observable, anterior, nuevo) ->
                habilitarBotonesDeRevision(nuevo));
        habilitarBotonesDeRevision(null);
        tablaLanzamientos.setPlaceholder(new Label("No hay lanzamientos que mostrar."));
    }

    public void setRepositorios(LanzamientoRepository lanzamientoRepository, ClienteRepository clienteRepository) {
        this.lanzamientoRepository = lanzamientoRepository;
        this.clienteRepository = clienteRepository;
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            clienteRepository.cargar();
            lanzamientoRepository.cargar(clienteRepository.obtenerTodos());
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
        LanzamientoMusical seleccionado = tablaLanzamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un lanzamiento de la tabla para editarlo.", true);
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        LanzamientoMusical seleccionado = tablaLanzamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un lanzamiento de la tabla para eliminarlo.", true);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el lanzamiento " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(seleccionado.getTitulo() + ", asociado a "
                + seleccionado.getCliente().getNombreCompleto() + ". Esta acción no se puede deshacer.");
        aplicarEstilos(confirmacion.getDialogPane());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                lanzamientoRepository.eliminar(seleccionado);
                refrescarTabla();
                mostrarMensaje("Lanzamiento " + seleccionado.getCodigo() + " eliminado.", false);
            } catch (SQLException e) {
                mostrarMensaje("No se pudo eliminar: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void onRegistrarDanio() {
        LanzamientoMusical seleccionado = tablaLanzamientos.getSelectionModel().getSelectedItem();
        if (!(seleccionado instanceof Revisable revisable)) {
            mostrarMensaje("Seleccione un vinilo o un CD: el formato digital no puede sufrir daño físico.", true);
            return;
        }
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Registrar daño");
        dialogo.setHeaderText(seleccionado.getTipo() + " " + seleccionado.getCodigo() + ": quedará En revisión.");
        dialogo.setContentText("Detalle del daño (ej. carátula rota, disco rayado):");
        aplicarEstilos(dialogo.getDialogPane());

        Optional<String> respuesta = dialogo.showAndWait();
        if (respuesta.isPresent()) {
            try {
                lanzamientoRepository.registrarDanio(revisable, respuesta.get());
                refrescarTabla();
                mostrarMensaje("Daño registrado en " + seleccionado.getCodigo() + ": quedó En revisión.", false);
            } catch (IllegalArgumentException e) {
                mostrarMensaje(e.getMessage(), true);
            } catch (SQLException e) {
                mostrarMensaje("No se pudo registrar el daño: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void onVerRevision() {
        LanzamientoMusical seleccionado = tablaLanzamientos.getSelectionModel().getSelectedItem();
        if (!(seleccionado instanceof Revisable revisable)) {
            mostrarMensaje("Seleccione un vinilo o un CD para ver su revisión.", true);
            return;
        }
        Alert aviso = new Alert(Alert.AlertType.INFORMATION);
        aviso.setTitle("Detalle de revisión");
        aviso.setHeaderText(seleccionado.getTipo() + " " + seleccionado.getCodigo());
        String detalle = revisable.getDetalleRevision();
        aviso.setContentText(detalle == null ? "Sin daños registrados." : "Daño registrado: " + detalle);
        aplicarEstilos(aviso.getDialogPane());
        aviso.showAndWait();
    }

    private void abrirFormulario(LanzamientoMusical aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_FORMULARIO));
            Parent raiz = loader.load();
            LanzamientoFormController formulario = loader.getController();
            formulario.configurar(lanzamientoRepository, clienteRepository, aEditar);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaLanzamientos.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Registrar lanzamiento" : "Editar lanzamiento " + aEditar.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(RUTA_ESTILOS).toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarMensaje(aEditar == null ? "Lanzamiento registrado correctamente."
                        : "Lanzamiento actualizado correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage(), true);
        }
    }

    private void habilitarBotonesDeRevision(LanzamientoMusical seleccionado) {
        boolean revisable = seleccionado instanceof Revisable;
        btnDanio.setDisable(!revisable);
        btnRevision.setDisable(!revisable);
    }

    private void refrescarTabla() {
        filtrarTabla(txtBuscar.getText());
        tablaLanzamientos.refresh();
        List<LanzamientoMusical> todos = lanzamientoRepository.obtenerTodos();
        int arrendados = 0;
        for (LanzamientoMusical lanzamiento : todos) {
            if (lanzamiento.estaArrendado()) {
                arrendados++;
            }
        }
        lblResumen.setText(todos.size() + " lanzamientos en el catálogo - " + arrendados + " arrendados");
    }

    private void filtrarTabla(String texto) {
        List<LanzamientoMusical> coincidencias = new ArrayList<>();
        for (LanzamientoMusical lanzamiento : lanzamientoRepository.obtenerTodos()) {
            if (lanzamiento.coincideCon(texto)) {
                coincidencias.add(lanzamiento);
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

    private String textoCosto(LanzamientoMusical lanzamiento) {
        String texto = formatearPesos(lanzamiento.calcularCostoFinal());
        if (lanzamiento.tieneDescuento()) {
            texto += " (-10 %)";
        }
        return texto;
    }

    private String formatearPesos(int valor) {
        return "$" + String.format(Locale.US, "%,d", valor).replace(',', '.');
    }
}
