package com.sisano.controller;

import com.sisano.config.RepositoryFactory;
import com.sisano.model.Paciente;
import com.sisano.model.Usuario;
import com.sisano.repository.IPacienteRepository;
import com.sisano.repository.IUsuarioRepository;
import com.sisano.repository.impl.PacienteRepositoryImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.Optional;

public class PacientesController {

    @FXML private TableView<Paciente> tablaPacientes;
    @FXML private TextField txtDni, txtNombre, txtEmail, txtTelefono;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private ComboBox<String> comboGenero;

    private IPacienteRepository repo = new PacienteRepositoryImpl();
    // NUEVO: Repositorio para crear automáticamente la cuenta del paciente
    private IUsuarioRepository usuarioRepo = RepositoryFactory.getUsuarioRepo();
    private Integer idEdicion = null;

    @FXML
    public void initialize() {
        cargarDatos();
        comboGenero.setItems(FXCollections.observableArrayList("Masculino", "Femenino"));

        tablaPacientes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) llenarFormulario(newVal);
        });
    }

    private void cargarDatos() {
        tablaPacientes.setItems(FXCollections.observableArrayList(repo.listarTodos()));
    }

    private void llenarFormulario(Paciente p) {
        idEdicion = p.getId();
        txtDni.setText(p.getDni());
        txtNombre.setText(p.getNombre());
        txtEmail.setText(p.getEmail());
        txtTelefono.setText(p.getTelefono());
        dpFechaNacimiento.setValue(p.getFechaNacimiento());

        if ("M".equals(p.getGenero())) comboGenero.setValue("Masculino");
        else if ("F".equals(p.getGenero())) comboGenero.setValue("Femenino");
    }

    @FXML
    private void buscarPorDni() {
        String dni = txtDni.getText().trim();
        if (dni.isEmpty()) {
            mostrarAlerta("Aviso", "Por favor ingresa un DNI para buscar.");
            return;
        }

        Paciente p = repo.buscarPorDni(dni);
        if (p != null) {
            llenarFormulario(p);
            mostrarAlerta("Éxito", "Paciente encontrado. Datos cargados en el formulario.");
            tablaPacientes.getSelectionModel().select(p);
        } else {
            mostrarAlerta("Información", "No existe paciente con ese DNI. Puedes registrarlo ahora.");
            txtNombre.clear();
            txtEmail.clear();
            txtTelefono.clear();
            dpFechaNacimiento.setValue(null);
            comboGenero.setValue(null);
            idEdicion = null;
        }
    }

    @FXML
    private void guardar() {
        if (txtDni.getText().isEmpty() || txtNombre.getText().isEmpty() || dpFechaNacimiento.getValue() == null) {
            mostrarAlerta("Error", "DNI, Nombre y Fecha de Nacimiento son obligatorios.");
            return;
        }

        Paciente p = new Paciente();
        p.setDni(txtDni.getText().trim());
        p.setNombre(txtNombre.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        p.setTelefono(txtTelefono.getText().trim());
        p.setFechaNacimiento(dpFechaNacimiento.getValue());

        String generoSel = comboGenero.getValue();
        p.setGenero(generoSel != null && generoSel.equals("Femenino") ? "F" : "M");

        boolean exito;
        if (idEdicion == null) {
            exito = repo.guardar(p);
            // NUEVO: Crear cuenta del portal automáticamente usando el DNI
            if (exito) {
                Paciente guardado = repo.buscarPorDni(p.getDni());
                if (guardado != null) {
                    Usuario u = new Usuario(
                            0, guardado.getDni(), guardado.getDni(), "PACIENTE", guardado.getNombre(), null, guardado.getId()
                    );
                    usuarioRepo.guardar(u);
                    mostrarAlerta("Paciente Registrado",
                            "Acceso al Portal creado automáticamente:\nUsuario: " + guardado.getDni() + "\nContraseña: " + guardado.getDni());
                    limpiar();
                    cargarDatos();
                    return;
                }
            }
        } else {
            p.setId(idEdicion);
            exito = repo.actualizar(p);
        }

        if (exito) {
            mostrarAlerta("Éxito", "Paciente guardado correctamente.");
            limpiar();
            cargarDatos();
        } else {
            mostrarAlerta("Error", "No se pudo guardar (revisa si el DNI ya existe).");
        }
    }

    @FXML
    private void eliminar() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Aviso", "Seleccione un paciente.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar a " + seleccionado.getNombre() + "?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (repo.eliminar(seleccionado.getId())) {
                mostrarAlerta("Éxito", "Paciente eliminado.");
                limpiar();
                cargarDatos();
            } else {
                mostrarAlerta("Error", "No se puede eliminar: tiene citas registradas.");
            }
        }
    }

    private void limpiar() {
        idEdicion = null;
        txtDni.clear();
        txtNombre.clear();
        txtEmail.clear();
        txtTelefono.clear();
        dpFechaNacimiento.setValue(null);
        comboGenero.setValue(null);
        tablaPacientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String msj) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msj);
        alert.showAndWait();
    }
}