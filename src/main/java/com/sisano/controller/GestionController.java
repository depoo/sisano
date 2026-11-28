package com.sisano.controller;

import com.sisano.model.Usuario;
import com.sisano.repository.impl.UsuarioRepositoryImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class GestionController {

    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TextField txtNombre, txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> comboRol;

    private UsuarioRepositoryImpl repo = new UsuarioRepositoryImpl();
    // CAMBIO: Guardamos el usuario completo en edición para no perder idMedico, idPaciente ni la contraseña actual
    private Usuario usuarioEnEdicion = null;

    @FXML
    public void initialize() {
        cargarRoles();
        cargarTabla();

        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) llenarFormulario(newVal);
        });
    }

    private void cargarRoles() {
        comboRol.setItems(FXCollections.observableArrayList("ADMIN", "SECRETARIO", "MEDICO", "PACIENTE"));
    }

    private void cargarTabla() {
        tablaUsuarios.setItems(FXCollections.observableArrayList(repo.listarTodos()));
    }

    private void llenarFormulario(Usuario u) {
        usuarioEnEdicion = u;
        txtNombre.setText(u.getNombreCompleto());
        txtUsername.setText(u.getUsername());
        // NUEVO: Por seguridad no mostramos la contraseña actual; solo se cambia si el Admin escribe una nueva
        txtPassword.clear();
        txtPassword.setPromptText("Dejar vacío para mantener actual");
        comboRol.setValue(u.getRol());
    }

    @FXML
    private void guardar() {
        if (txtUsername.getText().isEmpty() || comboRol.getValue() == null) {
            mostrarAlerta("Error", "Usuario y Rol son obligatorios.");
            return;
        }
        if (usuarioEnEdicion == null && txtPassword.getText().isEmpty()) {
            mostrarAlerta("Error", "Debes ingresar una contraseña para un usuario nuevo.");
            return;
        }

        Usuario u = new Usuario();
        u.setNombreCompleto(txtNombre.getText().trim());
        u.setUsername(txtUsername.getText().trim());
        u.setRol(comboRol.getValue());

        boolean exito;
        if (usuarioEnEdicion == null) {
            u.setPasswordHash(txtPassword.getText());
            exito = repo.guardar(u);
        } else {
            u.setId(usuarioEnEdicion.getId());
            // NUEVO: Si dejó el campo vacío, mantenemos la contraseña anterior; si escribió algo, la restablece
            String nuevaPass = txtPassword.getText().isEmpty()
                    ? usuarioEnEdicion.getPasswordHash()
                    : txtPassword.getText();
            u.setPasswordHash(nuevaPass);
            u.setIdMedico(usuarioEnEdicion.getIdMedico());
            u.setIdPaciente(usuarioEnEdicion.getIdPaciente());
            exito = repo.actualizar(u);
        }

        if (exito) {
            mostrarAlerta("Éxito", "Usuario guardado correctamente.");
            limpiar();
            cargarTabla();
        } else {
            mostrarAlerta("Error", "No se pudo guardar (Revisa si el usuario ya existe).");
        }
    }

    @FXML
    private void eliminar() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        if (repo.eliminar(seleccionado.getId())) {
            mostrarAlerta("Éxito", "Usuario eliminado.");
            limpiar();
            cargarTabla();
        }
    }

    @FXML
    private void limpiar() {
        usuarioEnEdicion = null;
        txtNombre.clear();
        txtUsername.clear();
        txtPassword.clear();
        txtPassword.setPromptText("••••••••");
        comboRol.setValue(null);
        tablaUsuarios.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}