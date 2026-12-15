package com.example.demo.controller;

import com.example.demo.dao.RepuestoDAOImpl;
import com.example.demo.exception.RepuestoException;
import com.example.demo.model.Bateria;
import com.example.demo.model.Filtro;
import com.example.demo.model.Neumatico;
import com.example.demo.model.Repuesto;
import com.example.demo.repository.RepuestoRepository;
import com.example.demo.repository.RepuestoRepositoryImpl;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepuestoController {

    private static final String TIPO_FILTRO = "Filtro";
    private static final String TIPO_NEUMATICO = "Neumatico";
    private static final String TIPO_BATERIA = "Bateria";
    private static final String CLASE_ERROR = "campo-error";

    // Formulario (campos comunes)
    @FXML private TextField txtId;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecio;
    @FXML private CheckBox chkOriginal;

    // Campos de Filtro
    @FXML private VBox boxFiltro;
    @FXML private CheckBox chkReutilizable;
    @FXML private ComboBox<String> cmbTipoFiltro;

    // Campos de Neumatico
    @FXML private VBox boxNeumatico;
    @FXML private CheckBox chkRadial;
    @FXML private ComboBox<String> cmbRodado;

    // Campos de Bateria
    @FXML private VBox boxBateria;
    @FXML private TextField txtMarca;
    @FXML private TextField txtVoltaje;
    @FXML private TextField txtCapacidad;
    @FXML private CheckBox chkSellada;

    // Otros controles
    @FXML private Label lblMensaje;
    @FXML private TextField txtBuscarId;
    @FXML private TextField txtFiltro;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    // Tabla
    @FXML private TableView<Repuesto> tablaRepuestos;
    @FXML private TableColumn<Repuesto, String> colId;
    @FXML private TableColumn<Repuesto, String> colTipo;
    @FXML private TableColumn<Repuesto, String> colDescripcion;
    @FXML private TableColumn<Repuesto, String> colOriginal;
    @FXML private TableColumn<Repuesto, String> colAnio;
    @FXML private TableColumn<Repuesto, String> colPrecio;
    @FXML private TableColumn<Repuesto, String> colDetalle;
    @FXML private TableColumn<Repuesto, String> colCompatibilidad;

    private final RepuestoRepository repository =
            new RepuestoRepositoryImpl(new RepuestoDAOImpl());

    private final ObservableList<Repuesto> datos = FXCollections.observableArrayList();
    private final List<Control> camposConError = new ArrayList<>();
    private Repuesto seleccionado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_FILTRO, TIPO_NEUMATICO, TIPO_BATERIA));
        cmbTipoFiltro.setItems(FXCollections.observableArrayList(Filtro.TIPOS_FILTRO));
        cmbRodado.setItems(FXCollections.observableArrayList(Neumatico.RODADOS));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposSegunTipo());

        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colOriginal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEsOriginal() ? "Sí" : "No"));
        colAnio.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAnioModeloCompatible())));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getPrecio())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        // Campo calculado: NO se persiste en la base de datos
        colCompatibilidad.setCellValueFactory(c -> new SimpleStringProperty(compatibilidad(c.getValue())));

        // Filtro sobre la tabla: datos -> FilteredList (filtra) -> SortedList (ordena por columnas)
        FilteredList<Repuesto> filtrados = new FilteredList<>(datos, r -> true);
        txtFiltro.textProperty().addListener((obs, anterior, nuevo) ->
                filtrados.setPredicate(r -> coincideConFiltro(r, nuevo)));
        SortedList<Repuesto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaRepuestos.comparatorProperty());
        tablaRepuestos.setItems(ordenados);

        tablaRepuestos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                seleccionar(nuevo);
            }
        });

        cargarTabla();

        // HelloApplication crea la ventana de 320x240; aquí se ajusta sin modificar esa clase
        Platform.runLater(() -> {
            Stage stage = (Stage) tablaRepuestos.getScene().getWindow();
            stage.setTitle("Taller mecánico - Gestión de repuestos");
            stage.setWidth(1150);
            stage.setHeight(700);
            stage.centerOnScreen();
        });
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void onCrear() {
        try {
            Repuesto nuevo = leerFormulario(null);
            if (nuevo == null) {
                return;
            }
            repository.crear(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto creado", "Se creó el repuesto con ID " + nuevo.getId() + ".");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        if (seleccionado == null) {
            return;
        }
        try {
            Repuesto modificado = leerFormulario(seleccionado.getId());
            if (modificado == null) {
                return;
            }
            if (!confirmar("Actualizar", "¿Desea guardar los cambios del repuesto " + seleccionado.getId() + "?")) {
                return;
            }
            repository.actualizar(modificado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto actualizado", "Los cambios se guardaron correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            return;
        }
        if (!confirmar("Eliminar", "¿Está seguro de eliminar el repuesto " + seleccionado.getId() + "?")) {
            return;
        }
        try {
            repository.eliminarPorId(seleccionado.getId());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto eliminado", "El repuesto fue eliminado.");
            limpiarFormulario();
            cargarTabla();
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void onListar() {
        cargarTabla();
    }

    /** Flujo completo: Controller -> Repository -> DAO -> Oracle. Muestra el resultado en un Alert. */
    @FXML
    private void onBuscar() {
        Integer idLeido = leerEntero(txtBuscarId);
        if (idLeido == null || idLeido <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido", "Ingrese un ID numérico mayor que 0.");
            return;
        }
        long id = idLeido;
        try {
            Optional<Repuesto> encontrado = repository.mostrarPorId(id);
            if (encontrado.isPresent()) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto " + id, describir(encontrado.get()));
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados", "No existe un repuesto con ID " + id + ".");
            }
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ formulario

    /**
     * Valida el formulario (marca los campos con error y muestra los mensajes) y construye el objeto.
     * Devuelve null si hay errores. El modelo vuelve a validar en sus setters.
     */
    private Repuesto leerFormulario(Long id) {
        if (!validarFormulario()) {
            return null;
        }
        String tipo = cmbTipo.getValue();
        String descripcion = textoDe(txtDescripcion);
        Integer anio = leerEntero(txtAnio);
        Double precio = leerDecimal(txtPrecio);
        boolean original = chkOriginal.isSelected();

        return switch (tipo) {
            case TIPO_FILTRO -> new Filtro(id, original, descripcion, anio, precio,
                    chkReutilizable.isSelected(), cmbTipoFiltro.getValue());
            case TIPO_NEUMATICO -> new Neumatico(id, original, descripcion, anio, precio,
                    chkRadial.isSelected(), cmbRodado.getValue());
            default -> new Bateria(id, original, descripcion, anio, precio,
                    textoDe(txtMarca), chkSellada.isSelected(), leerEntero(txtVoltaje), leerDecimal(txtCapacidad));
        };
    }

    private boolean validarFormulario() {
        limpiarErrores();
        List<String> errores = new ArrayList<>();

        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            marcar(cmbTipo);
            errores.add("Seleccione el tipo de repuesto.");
        }

        String descripcion = textoDe(txtDescripcion);
        if (descripcion.isEmpty()) {
            marcar(txtDescripcion);
            errores.add("La descripción es obligatoria.");
        } else if (descripcion.length() > Repuesto.LARGO_MAX_DESCRIPCION) {
            marcar(txtDescripcion);
            errores.add("La descripción no puede superar los " + Repuesto.LARGO_MAX_DESCRIPCION + " caracteres.");
        }

        int anioMaximo = Year.now().getValue() + 1;
        Integer anio = leerEntero(txtAnio);
        if (anio == null) {
            marcar(txtAnio);
            errores.add("El año debe ser un número entero.");
        } else if (anio < Repuesto.ANIO_MINIMO || anio > anioMaximo) {
            marcar(txtAnio);
            errores.add("El año debe estar entre " + Repuesto.ANIO_MINIMO + " y " + anioMaximo + ".");
        }

        Double precio = leerDecimal(txtPrecio);
        if (precio == null) {
            marcar(txtPrecio);
            errores.add("El precio debe ser un número.");
        } else if (precio <= 0) {
            marcar(txtPrecio);
            errores.add("El precio debe ser mayor que 0.");
        }

        if (TIPO_FILTRO.equals(tipo)) {
            String tipoFiltro = cmbTipoFiltro.getValue();
            if (tipoFiltro == null || !Filtro.TIPOS_FILTRO.contains(tipoFiltro)) {
                marcar(cmbTipoFiltro);
                errores.add("Seleccione un tipo de filtro válido.");
            }
        } else if (TIPO_NEUMATICO.equals(tipo)) {
            String rodado = cmbRodado.getValue();
            if (rodado == null || !Neumatico.RODADOS.contains(rodado)) {
                marcar(cmbRodado);
                errores.add("Seleccione un rodado válido.");
            }
        } else if (TIPO_BATERIA.equals(tipo)) {
            String marca = textoDe(txtMarca);
            if (marca.isEmpty()) {
                marcar(txtMarca);
                errores.add("La marca es obligatoria.");
            } else if (marca.length() > Bateria.LARGO_MAX_MARCA) {
                marcar(txtMarca);
                errores.add("La marca no puede superar los " + Bateria.LARGO_MAX_MARCA + " caracteres.");
            }

            Integer voltaje = leerEntero(txtVoltaje);
            if (voltaje == null) {
                marcar(txtVoltaje);
                errores.add("El voltaje debe ser un número entero.");
            } else if (voltaje < Bateria.VOLTAJE_MIN || voltaje > Bateria.VOLTAJE_MAX) {
                marcar(txtVoltaje);
                errores.add("El voltaje debe estar entre " + Bateria.VOLTAJE_MIN + " y " + Bateria.VOLTAJE_MAX + " V.");
            }

            Double capacidad = leerDecimal(txtCapacidad);
            if (capacidad == null) {
                marcar(txtCapacidad);
                errores.add("La capacidad debe ser un número.");
            } else if (capacidad <= 0 || capacidad > Bateria.CAPACIDAD_MAX) {
                marcar(txtCapacidad);
                errores.add("La capacidad debe ser mayor que 0 y hasta " + Bateria.CAPACIDAD_MAX + " Ah.");
            }
        }

        if (!errores.isEmpty()) {
            lblMensaje.setText(String.join("\n", errores));
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ feedback visual

    private void marcar(Control control) {
        if (!control.getStyleClass().contains(CLASE_ERROR)) {
            control.getStyleClass().add(CLASE_ERROR);
            camposConError.add(control);
        }
    }

    private void limpiarErrores() {
        for (Control c : camposConError) {
            c.getStyleClass().remove(CLASE_ERROR);
        }
        camposConError.clear();
        lblMensaje.setText("");
    }

    // ------------------------------------------------------------------ utilidades de lectura

    private String textoDe(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private Integer leerEntero(TextField campo) {
        try {
            return Integer.parseInt(textoDe(campo));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double leerDecimal(TextField campo) {
        try {
            double valor = Double.parseDouble(textoDe(campo).replace(',', '.'));
            return Double.isFinite(valor) ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ estado del formulario

    private void seleccionar(Repuesto r) {
        limpiarErrores();
        seleccionado = r;
        txtId.setText(String.valueOf(r.getId()));
        txtDescripcion.setText(r.getDescripcion());
        txtAnio.setText(String.valueOf(r.getAnioModeloCompatible()));
        txtPrecio.setText(String.valueOf(r.getPrecio()));
        chkOriginal.setSelected(r.getEsOriginal());

        if (r instanceof Filtro f) {
            cmbTipo.setValue(TIPO_FILTRO);
            chkReutilizable.setSelected(f.getEsReutilizable());
            cmbTipoFiltro.setValue(f.getTipoFiltro());
        } else if (r instanceof Neumatico n) {
            cmbTipo.setValue(TIPO_NEUMATICO);
            chkRadial.setSelected(n.getEsRadial());
            cmbRodado.setValue(n.getRodado());
        } else if (r instanceof Bateria b) {
            cmbTipo.setValue(TIPO_BATERIA);
            txtMarca.setText(b.getMarca());
            txtVoltaje.setText(String.valueOf(b.getVoltaje()));
            txtCapacidad.setText(String.valueOf(b.getCapacidadAh()));
            chkSellada.setSelected(b.getEsSellada());
        }
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    private void limpiarFormulario() {
        limpiarErrores();
        seleccionado = null;
        tablaRepuestos.getSelectionModel().clearSelection();
        txtId.clear();
        txtDescripcion.clear();
        txtAnio.clear();
        txtPrecio.clear();
        txtBuscarId.clear();
        txtMarca.clear();
        txtVoltaje.clear();
        txtCapacidad.clear();
        chkOriginal.setSelected(false);
        chkReutilizable.setSelected(false);
        chkRadial.setSelected(false);
        chkSellada.setSelected(false);
        cmbTipo.setValue(null);
        cmbTipoFiltro.setValue(null);
        cmbRodado.setValue(null);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private void actualizarCamposSegunTipo() {
        String tipo = cmbTipo.getValue();
        mostrar(boxFiltro, TIPO_FILTRO.equals(tipo));
        mostrar(boxNeumatico, TIPO_NEUMATICO.equals(tipo));
        mostrar(boxBateria, TIPO_BATERIA.equals(tipo));
    }

    private void mostrar(VBox caja, boolean visible) {
        caja.setVisible(visible);
        caja.setManaged(visible);
    }

    private void cargarTabla() {
        try {
            datos.setAll(repository.listar());
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ presentación

    /** Campo calculado: no se persiste en la base de datos. */
    private String compatibilidad(Repuesto r) {
        return r.getAnioModeloCompatible() < 2010 ? "Vehículo Antiguo" : "Vehículo Moderno";
    }

    private boolean coincideConFiltro(Repuesto r, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        String contenido = (r.getId() + " " + r.getTipo() + " " + r.getDescripcion() + " "
                + r.getDetalle() + " " + compatibilidad(r)).toLowerCase();
        return contenido.contains(buscado);
    }

    private String describir(Repuesto r) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(r.getId()).append('\n');
        sb.append("Tipo: ").append(r.getTipo()).append('\n');
        sb.append("Descripción: ").append(r.getDescripcion()).append('\n');
        sb.append("Original: ").append(r.getEsOriginal() ? "Sí" : "No").append('\n');
        sb.append("Año del modelo compatible: ").append(r.getAnioModeloCompatible())
                .append(" (").append(compatibilidad(r)).append(")\n");
        sb.append("Precio: ").append(String.format("%.2f", r.getPrecio())).append('\n');

        if (r instanceof Filtro f) {
            sb.append("Tipo de filtro: ").append(f.getTipoFiltro()).append('\n');
            sb.append("Reutilizable: ").append(f.getEsReutilizable() ? "Sí" : "No");
        } else if (r instanceof Neumatico n) {
            sb.append("Rodado: ").append(n.getRodado()).append('\n');
            sb.append("Radial: ").append(n.getEsRadial() ? "Sí" : "No");
        } else if (r instanceof Bateria b) {
            sb.append("Marca: ").append(b.getMarca()).append('\n');
            sb.append("Voltaje: ").append(b.getVoltaje()).append(" V\n");
            sb.append("Capacidad: ").append(String.format("%.1f", b.getCapacidadAh())).append(" Ah\n");
            sb.append("Sellada: ").append(b.getEsSellada() ? "Sí" : "No");
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ alertas

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
