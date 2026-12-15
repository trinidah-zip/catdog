package cl.duoc.catdog.controller;

import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.model.EstadoAtencion;
import cl.duoc.catdog.model.Gato;
import cl.duoc.catdog.model.Mascota;
import cl.duoc.catdog.model.NivelEnergia;
import cl.duoc.catdog.model.NivelIndependencia;
import cl.duoc.catdog.model.Perro;
import cl.duoc.catdog.model.Propietario;
import cl.duoc.catdog.model.TipoPelo;
import cl.duoc.catdog.repository.ClinicaRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private Label lblMensaje;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<EstadoAtencion> cmbEstado;
    @FXML private ComboBox<NivelEnergia> cmbEnergia;
    @FXML private TextField txtRaza;
    @FXML private ComboBox<NivelIndependencia> cmbIndependencia;
    @FXML private ComboBox<TipoPelo> cmbPelo;
    @FXML private ComboBox<Propietario> cmbPropietario;
    @FXML private CheckBox chkNuevoPropietario;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombresPropietario;
    @FXML private TextField txtApellidoPaterno;
    @FXML private TextField txtApellidoMaterno;
    @FXML private TextField txtTelefono;

    private ClinicaRepository repositorio;
    private Mascota mascotaEnEdicion;
    private boolean guardado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Perro", "Gato"));
        cmbEnergia.setItems(FXCollections.observableArrayList(NivelEnergia.values()));
        cmbIndependencia.setItems(FXCollections.observableArrayList(NivelIndependencia.values()));
        cmbPelo.setItems(FXCollections.observableArrayList(TipoPelo.values()));
        cmbTipo.valueProperty().addListener((obs, antes, tipo) -> habilitarDatosPropios(tipo));
        habilitarDatosPropios(null);

        chkNuevoPropietario.selectedProperty().addListener((obs, antes, nuevo) -> {
            cmbPropietario.setDisable(nuevo);
            txtRut.setDisable(!nuevo);
            txtNombresPropietario.setDisable(!nuevo);
            txtApellidoPaterno.setDisable(!nuevo);
            txtApellidoMaterno.setDisable(!nuevo);
            txtTelefono.setDisable(!nuevo);
        });
        txtRut.setDisable(true);
        txtNombresPropietario.setDisable(true);
        txtApellidoPaterno.setDisable(true);
        txtApellidoMaterno.setDisable(true);
        txtTelefono.setDisable(true);
    }

    public void iniciar(ClinicaRepository repositorio, Mascota mascota) {
        this.repositorio = repositorio;
        this.mascotaEnEdicion = mascota;
        try {
            cmbPropietario.setItems(FXCollections.observableArrayList(repositorio.listarPropietarios()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cargar los propietarios: " + e.getMessage());
        }
        if (mascota == null) {
            cmbEstado.setItems(FXCollections.observableArrayList(EstadoAtencion.primero()));
            cmbEstado.setValue(EstadoAtencion.primero());
            cmbEstado.setDisable(true);
        } else {
            cargarDatos(mascota);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        try {
            Mascota mascota = construirMascota();
            if (mascotaEnEdicion == null) {
                repositorio.registrarMascota(mascota, chkNuevoPropietario.isSelected());
            } else {
                repositorio.actualizarMascota(mascota);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Mascota construirMascota() throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de mascota (Perro o Gato).");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        int edad = leerEntero(txtEdad.getText(), "La edad");
        double peso = leerDecimal(txtPeso.getText(), "El peso");
        EstadoAtencion estado = cmbEstado.getValue();
        Propietario propietario = leerPropietario();

        if ("Perro".equals(tipo)) {
            return new Perro(codigo, nombre, edad, peso, estado, propietario, cmbEnergia.getValue(), txtRaza.getText());
        }
        return new Gato(codigo, nombre, edad, peso, estado, propietario, cmbIndependencia.getValue(), cmbPelo.getValue());
    }

    private Propietario leerPropietario() throws ValidacionException {
        if (chkNuevoPropietario.isSelected()) {
            return new Propietario(txtRut.getText(), txtNombresPropietario.getText(), txtApellidoPaterno.getText(), txtApellidoMaterno.getText(), txtTelefono.getText());
        }
        Propietario seleccionado = cmbPropietario.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Seleccione un propietario o registre uno nuevo.");
        }
        return seleccionado;
    }

    private int leerEntero(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(campo + " es obligatoria.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número entero.");
        }
    }

    private double leerDecimal(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número (ej. 12.5).");
        }
    }

    private void habilitarDatosPropios(String tipo) {
        boolean esPerro = "Perro".equals(tipo);
        boolean esGato = "Gato".equals(tipo);
        cmbEnergia.setDisable(!esPerro);
        txtRaza.setDisable(!esPerro);
        cmbIndependencia.setDisable(!esGato);
        cmbPelo.setDisable(!esGato);
    }

    private void cargarDatos(Mascota m) {
        lblTitulo.setText("Editar mascota");
        cmbTipo.setValue(m.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(m.getCodigoFicha());
        txtCodigo.setDisable(true); // el identificador no es editable
        txtNombre.setText(m.getNombre());
        txtEdad.setText(String.valueOf(m.getEdad()));
        txtPeso.setText(String.valueOf(m.getPeso()));

        List<EstadoAtencion> opciones = new ArrayList<>();
        opciones.add(m.getEstado());
        if (m.getEstado().siguiente() != null) {
            opciones.add(m.getEstado().siguiente());
        }
        cmbEstado.setItems(FXCollections.observableArrayList(opciones));
        cmbEstado.setValue(m.getEstado());

        if (m instanceof Perro p) {
            cmbEnergia.setValue(p.getNivelEnergia());
            txtRaza.setText(p.getRaza());
        } else if (m instanceof Gato g) {
            cmbIndependencia.setValue(g.getNivelIndependencia());
            cmbPelo.setValue(g.getTipoPelo());
        }
        cmbPropietario.getItems().stream()
                .filter(p -> p.getRut().equals(m.getPropietario().getRut()))
                .findFirst()
                .ifPresent(cmbPropietario::setValue);
        cmbPropietario.setDisable(true);
        chkNuevoPropietario.setDisable(true);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }
}
