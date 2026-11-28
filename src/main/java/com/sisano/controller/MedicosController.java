package com.sisano.controller;

import com.sisano.config.RepositoryFactory;
import com.sisano.model.Medico;
import com.sisano.model.Usuario;
import com.sisano.repository.IMedicoRepository;
import com.sisano.repository.IUsuarioRepository;
import com.sisano.repository.impl.EspecialidadRepositoryImpl;
import com.sisano.repository.impl.MedicoRepositoryImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.Optional;

public class MedicosController {

    @FXML private TableView<Medico> tablaMedicos;
    @FXML private TextField txtCodigo, txtNombre, txtEmail, txtTelefono;
    @FXML private ComboBox<String> comboEspecialidad;
    @FXML private ComboBox<String> comboSexo;

    private IMedicoRepository repo = new MedicoRepositoryImpl();
    private EspecialidadRepositoryImpl especialidadRepo = new EspecialidadRepositoryImpl();
    // NUEVO: Repositorio para crear la cuenta del médico automáticamente
    private IUsuarioRepository usuarioRepo = RepositoryFactory.getUsuarioRepo();

    private Integer idActual = null;

    @FXML
    public void initialize() {
        configurarCombos();
        cargarTabla();

        tablaMedicos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                llenarFormulario(newSelection);
            }
        });
    }

    private void configurarCombos() {
        cargarEspecialidades();
        comboSexo.setItems(FXCollections.observableArrayList("Masculino", "Femenino"));
    }

    private void cargarEspecialidades() {
        comboEspecialidad.setItems(FXCollections.observableArrayList(especialidadRepo.listarNombres()));
    }

    @FXML
    private void nuevaEspecialidad() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nueva Especialidad");
        dialog.setHeaderText("Agregar al catálogo");
        dialog.setContentText("Nombre de la especialidad:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nombre -> {
            if (nombre.trim().isEmpty()) return;
            if (especialidadRepo.guardar(nombre.trim())) {
                cargarEspecialidades();
                comboEspecialidad.setValue(nombre.trim());
                mostrarAlerta("Éxito", "Especialidad añadida correctamente.");
            } else {
                mostrarAlerta("Aviso", "Esa especialidad ya existe o hubo un error.");
            }
        });
    }

    // NUEVO: Permite eliminar especialidades que no estén asignadas a ningún médico
    @FXML
    private void eliminarEspecialidad() {
        String sel = comboEspecialidad.getValue();
        if (sel == null || sel.trim().isEmpty()) {
            mostrarAlerta("Aviso", "Selecciona una especialidad en la lista para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la especialidad '" + sel.trim() + "'?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (especialidadRepo.eliminar(sel.trim())) {
                cargarEspecialidades();
                comboEspecialidad.setValue(null);
                mostrarAlerta("Éxito", "Especialidad eliminada del catálogo.");
            } else {
                mostrarAlerta("Aviso", "No se pudo eliminar (puede estar asignada a un médico).");
            }
        }
    }

    private void cargarTabla() {
        tablaMedicos.setItems(FXCollections.observableArrayList(repo.listarTodos()));
    }

    private void llenarFormulario(Medico m) {
        idActual = m.getId();
        txtCodigo.setText(m.getCodigo());
        // CAMBIO: Usar getNombre() en vez de getNombreFormal() para evitar "Dr. Dr."
        txtNombre.setText(m.getNombre());
        txtEmail.setText(m.getEmail());
        txtTelefono.setText(m.getTelefono());
        comboEspecialidad.setValue(m.getEspecialidad());

        if ("M".equals(m.getSexo())) comboSexo.setValue("Masculino");
        else if ("F".equals(m.getSexo())) comboSexo.setValue("Femenino");
    }

    @FXML
    private void guardar() {
        if (txtNombre.getText().isEmpty() || comboSexo.getValue() == null) {
            mostrarAlerta("Error", "El nombre y el sexo son obligatorios.");
            return;
        }

        String sexoDb = comboSexo.getValue().equals("Masculino") ? "M" : "F";
        String especialidadFinal = comboEspecialidad.getValue();
        if (especialidadFinal == null || especialidadFinal.trim().isEmpty()) {
            especialidadFinal = "Medicina General";
        }

        int idParaGuardar = (idActual == null) ? 0 : idActual;

        Medico m = new Medico(
                idParaGuardar,
                txtCodigo.getText(),
                txtNombre.getText().trim(),
                especialidadFinal,
                txtEmail.getText(),
                txtTelefono.getText(),
                sexoDb
        );

        boolean exito;
        if (idActual == null) {
            exito = repo.guardar(m);
            // NUEVO: Crear cuenta de acceso automáticamente para el médico
            if (exito) {
                String userMed = m.getCodigo().toLowerCase();
                Usuario u = new Usuario(0, userMed, "123456", "MEDICO", m.getNombreFormal(), m.getId(), null);
                usuarioRepo.guardar(u);
                mostrarAlerta("Médico Registrado",
                        "Médico guardado y acceso creado:\nUsuario: " + userMed + "\nContraseña inicial: 123456");
                limpiar();
                cargarTabla();
                return;
            }
        } else {
            exito = repo.actualizar(m);
        }

        if (exito) {
            mostrarAlerta("Éxito", "Operación realizada correctamente.");
            limpiar();
            cargarTabla();
        } else {
            mostrarAlerta("Error", "No se pudo guardar en la base de datos.");
        }
    }

    @FXML
    private void eliminar() {
        Medico seleccionado = tablaMedicos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            if (repo.eliminar(seleccionado.getId())) {
                mostrarAlerta("Eliminado", "Médico eliminado.");
                limpiar();
                cargarTabla();
            } else {
                mostrarAlerta("Error", "No se puede eliminar: tiene horarios o citas asociadas.");
            }
        } else {
            mostrarAlerta("Aviso", "Selecciona un médico de la tabla.");
        }
    }

    @FXML
    private void limpiar() {
        idActual = null;
        txtCodigo.clear();
        txtNombre.clear();
        txtEmail.clear();
        txtTelefono.clear();
        comboEspecialidad.setValue(null);
        comboSexo.setValue(null);
        tablaMedicos.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String msj) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msj);
        alert.showAndWait();
    }
}