package cl.duoc.catdog.controller;

import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.model.Gato;
import cl.duoc.catdog.model.Mascota;
import cl.duoc.catdog.model.Perro;
import cl.duoc.catdog.model.Vacunable;
import cl.duoc.catdog.repository.ClinicaRepository;


import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class PrincipalController {

    private static final String TODOS = "Todos";

    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Mascota> tablaMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colPropietario;
    @FXML private TableColumn<Mascota, String> colEstado;
    @FXML private TableColumn<Mascota, String> colValor;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnVacunar;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    private ClinicaRepository repositorio;
    private final ObservableList<Mascota> mascotas = FXCollections.observableArrayList();
    private final FilteredList<Mascota> filtradas = new FilteredList<>(mascotas, m -> true);

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoFicha()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colPropietario.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getPropietario().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().getValorCalculado())));
        colValor.setStyle("-fx-alignment: CENTER-RIGHT;");

        tablaMascotas.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Mascota m, boolean vacia) {
                super.updateItem(m, vacia);
                getStyleClass().removeAll("fila-registrado", "fila-en-atencion", "fila-dado-de-alta");
                if (!vacia && m != null) {
                    getStyleClass().add(m.getEstado().getClaseCss());
                }
            }
        });

        SortedList<Mascota> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tablaMascotas.comparatorProperty());
        tablaMascotas.setItems(ordenadas);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, "Perro", "Gato"));
        cmbFiltroTipo.setValue(TODOS);
        txtBusqueda.textProperty().addListener((obs, antes, ahora) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, antes, ahora) -> aplicarFiltros());

        mascotas.addListener((javafx.collections.ListChangeListener<Mascota>) c -> actualizarIndicadores());

        var sinSeleccion = tablaMascotas.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnAvanzar.disableProperty().bind(sinSeleccion);
        btnVacunar.disableProperty().bind(sinSeleccion);
        actualizarIndicadores();
    }

    public void iniciar(ClinicaRepository repositorio) {
        this.repositorio = repositorio;
        cargarMascotas();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        if (seleccionada.getEstado().esUltimo()) {
            Alertas.error("Edición no permitida", "La ficha " + seleccionada.getCodigoFicha()
                    + " está en estado " + seleccionada.getEstado() + " y no puede editarse.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        if (!Alertas.confirmar("Eliminar mascota",
                "¿Desea eliminar la ficha " + seleccionada.getCodigoFicha() + " (" + seleccionada.getNombre() + ")?")) {
            return;
        }
        try {
            repositorio.eliminarMascota(seleccionada.getCodigoFicha());
            cargarMascotas();
        } catch (ValidacionException e) {
            Alertas.error("No se pudo eliminar", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionada.getCodigoFicha());
            cargarMascotas();
        } catch (ValidacionException e) {
            Alertas.error("No se pudo avanzar el estado", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onVacunar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada instanceof Vacunable vacunable) {
            Alertas.info("Vacunación", vacunable.aplicarVacuna());
        }
    }

    private void abrirFormulario(Mascota paraEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl.duoc.catdog.view/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController controlador = loader.getController();
            controlador.iniciar(repositorio, paraEditar);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaMascotas.getScene().getWindow());
            ventana.setTitle(paraEditar == null ? "Registrar mascota" : "Editar mascota");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarMascotas();
            }
        } catch (IOException e) {
            Alertas.error("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarMascotas() {
        try {
            mascotas.setAll(repositorio.listarMascotas());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase(Locale.ROOT);
        String tipo = cmbFiltroTipo.getValue();
        filtradas.setPredicate(m -> {
            boolean coincideTipo = tipo == null || TODOS.equals(tipo) || m.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || m.getCodigoFicha().toLowerCase(Locale.ROOT).contains(texto)
                    || m.getPropietario().getRut().toLowerCase(Locale.ROOT).contains(texto)
                    || m.getPropietario().getNombreCompleto().toLowerCase(Locale.ROOT).contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void actualizarIndicadores() {
        double total = 0;
        for (Mascota m : mascotas) {
            total += m.getValorCalculado();
        }
        lblCantidad.setText("Mascotas registradas: " + mascotas.size());
        lblTotal.setText("Suma de costos: " + formatearPesos(total));
    }

    private String formatearPesos(double valor) {
        return "$" + String.format(Locale.forLanguageTag("es-CL"), "%,.0f", valor);
    }
}
