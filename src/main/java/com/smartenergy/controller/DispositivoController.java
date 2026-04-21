package com.smartenergy.controller;

import java.util.Optional;

import com.smartenergy.model.Dispositivo;
import com.smartenergy.service.DataInitializer;
import com.smartenergy.service.DispositivoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DispositivoController implements Initializable {

    private final DispositivoService dispositivoService = new DispositivoService();

    @FXML
    private TableView<Dispositivo> dispositivosTable;

    @FXML
    private TableColumn<Dispositivo, String> nombreColumn;

    @FXML
    private TableColumn<Dispositivo, String> tipoColumn;

    @FXML
    private TableColumn<Dispositivo, String> potenciaColumn;

    @FXML
    private TableColumn<Dispositivo, String> estadoColumn;

    @FXML
    private Label detalleNombreLabel;

    @FXML
    private Label detalleTipoLabel;

    @FXML
    private Label detallePotenciaLabel;

    @FXML
    private Label detalleEstadoLabel;

    @FXML
    private Button editarButton;

    @FXML
    private Button eliminarButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeColumns();
        initializeSelection();
        new DataInitializer().initializeIfEmpty();
        loadDispositivos();
        clearDetails();
    }

    @FXML
    private void onNuevo() {
        Optional<Dispositivo> nuevoDispositivo = showDispositivoDialog(null);
        nuevoDispositivo.ifPresent(dispositivo -> {
            dispositivoService.save(dispositivo);
            loadDispositivos();
        });
    }

    @FXML
    private void onEditar() {
        Dispositivo selected = dispositivosTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Optional<Dispositivo> editado = showDispositivoDialog(selected);
        editado.ifPresent(dispositivoActualizado -> {
            dispositivoActualizado.setId(selected.getId());
            dispositivoService.update(dispositivoActualizado);
            loadDispositivos();
            reselectById(selected.getId());
        });
    }

    @FXML
    private void onEliminar() {
        Dispositivo selected = dispositivosTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminacion");
        confirm.setHeaderText("Eliminar dispositivo");
        confirm.setContentText("Se eliminara '" + selected.getNombre() + "'. Esta accion no se puede deshacer.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            dispositivoService.delete(selected.getId());
            loadDispositivos();
            clearDetails();
        }
    }

    private void initializeColumns() {
        nombreColumn.setCellValueFactory(cell -> new SimpleStringProperty(valueOrDash(cell.getValue().getNombre())));
        tipoColumn.setCellValueFactory(cell -> new SimpleStringProperty(valueOrDash(cell.getValue().getTipo())));
        potenciaColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getPotenciaNominalW() == null
                        ? "-"
                        : String.format("%.0f W", cell.getValue().getPotenciaNominalW())));
        estadoColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(Boolean.TRUE.equals(cell.getValue().getActivo()) ? "Activo" : "Inactivo"));
    }

    private void initializeSelection() {
        dispositivosTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected == null) {
                clearDetails();
                return;
            }
            showDetails(selected);
        });
    }

    private void loadDispositivos() {
        List<Dispositivo> dispositivos = dispositivoService.findAll();
        dispositivosTable.setItems(FXCollections.observableArrayList(dispositivos));
    }

    private void showDetails(Dispositivo dispositivo) {
        detalleNombreLabel.setText(valueOrDash(dispositivo.getNombre()));
        detalleTipoLabel.setText(valueOrDash(dispositivo.getTipo()));
        detallePotenciaLabel.setText(dispositivo.getPotenciaNominalW() == null
                ? "-"
                : String.format("%.0f W", dispositivo.getPotenciaNominalW()));
        detalleEstadoLabel.setText(Boolean.TRUE.equals(dispositivo.getActivo()) ? "Activo" : "Inactivo");
        editarButton.setDisable(false);
        eliminarButton.setDisable(false);
    }

    private void clearDetails() {
        detalleNombreLabel.setText("-");
        detalleTipoLabel.setText("-");
        detallePotenciaLabel.setText("-");
        detalleEstadoLabel.setText("-");
        editarButton.setDisable(true);
        eliminarButton.setDisable(true);
    }

    private Optional<Dispositivo> showDispositivoDialog(Dispositivo base) {
        boolean isEdit = base != null;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(isEdit ? "Editar dispositivo" : "Nuevo dispositivo");
        alert.setHeaderText(isEdit ? "Actualizar datos del dispositivo" : "Crear nuevo dispositivo");

        ButtonType guardarButton = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(guardarButton, ButtonType.CANCEL);

        TextField nombreField = new TextField(isEdit ? valueOrEmpty(base.getNombre()) : "");
        TextField tipoField = new TextField(isEdit ? valueOrEmpty(base.getTipo()) : "");
        TextField potenciaField = new TextField(
                isEdit && base.getPotenciaNominalW() != null ? String.valueOf(base.getPotenciaNominalW()) : "");
        TextField estadoField = new TextField(isEdit ? (Boolean.TRUE.equals(base.getActivo()) ? "activo" : "inactivo") : "activo");

        nombreField.setPromptText("Nombre");
        tipoField.setPromptText("Tipo");
        potenciaField.setPromptText("Potencia nominal en W");
        estadoField.setPromptText("activo o inactivo");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(nombreField, 1, 0);
        grid.add(new Label("Tipo:"), 0, 1);
        grid.add(tipoField, 1, 1);
        grid.add(new Label("Potencia (W):"), 0, 2);
        grid.add(potenciaField, 1, 2);
        grid.add(new Label("Estado:"), 0, 3);
        grid.add(estadoField, 1, 3);
        alert.getDialogPane().setContent(grid);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty() || result.get() != guardarButton) {
            return Optional.empty();
        }

        String nombre = nombreField.getText().trim();
        String tipo = tipoField.getText().trim();
        Double potencia = parseDoubleOrDefault(potenciaField.getText().trim(), 0.0);
        boolean activo = !"inactivo".equalsIgnoreCase(estadoField.getText().trim());

        if (nombre.isBlank() || tipo.isBlank()) {
            Alert error = new Alert(Alert.AlertType.ERROR, "Nombre y tipo son obligatorios.");
            error.setHeaderText("Datos invalidos");
            error.showAndWait();
            return Optional.empty();
        }

        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setNombre(nombre);
        dispositivo.setTipo(tipo);
        dispositivo.setPotenciaNominalW(potencia);
        dispositivo.setActivo(activo);
        return Optional.of(dispositivo);
    }

    private void reselectById(Long id) {
        for (Dispositivo dispositivo : dispositivosTable.getItems()) {
            if (dispositivo.getId().equals(id)) {
                dispositivosTable.getSelectionModel().select(dispositivo);
                return;
            }
        }
    }

    private Double parseDoubleOrDefault(String value, Double fallback) {
        try {
            return value.isBlank() ? fallback : Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
