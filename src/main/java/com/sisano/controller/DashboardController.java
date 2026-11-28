package com.sisano.controller;

import com.sisano.App;
import com.sisano.config.SessionManager;
import com.sisano.model.Usuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import java.io.IOException;

public class DashboardController {

    @FXML private Label lblUsuario;
    @FXML private StackPane contentArea;

    @FXML private Button btnInicio;
    @FXML private Button btnMedicos;
    @FXML private Button btnSalas;
    @FXML private Button btnAsignacion;
    @FXML private Button btnCitas;
    @FXML private Button btnPacientes;
    @FXML private Button btnGestion;
    @FXML private Button btnAgendaMedico;
    @FXML private Button btnPortalPaciente;

    @FXML
    public void initialize() {
        Usuario u = SessionManager.getInstance().getUsuarioActual();

        if (u != null) {
            lblUsuario.setText(u.getNombreCompleto() + " (" + u.getRol() + ")");
            aplicarPermisos(u.getRol());
            cargarVistaInicial(u.getRol());
        } else {
            mostrarInicio();
        }
    }

    private void aplicarPermisos(String rol) {
        // Por defecto ocultamos los paneles exclusivos de Médico y Paciente
        ocultarBoton(btnAgendaMedico);
        ocultarBoton(btnPortalPaciente);

        if ("SECRETARIO".equals(rol)) {
            ocultarBoton(btnMedicos);
            ocultarBoton(btnSalas);
            ocultarBoton(btnGestion);
        } else if ("MEDICO".equals(rol)) {
            ocultarBoton(btnInicio);
            ocultarBoton(btnMedicos);
            ocultarBoton(btnSalas);
            ocultarBoton(btnAsignacion);
            ocultarBoton(btnCitas);
            ocultarBoton(btnPacientes);
            ocultarBoton(btnGestion);
            mostrarBoton(btnAgendaMedico);
        } else if ("PACIENTE".equals(rol)) {
            ocultarBoton(btnInicio);
            ocultarBoton(btnMedicos);
            ocultarBoton(btnSalas);
            ocultarBoton(btnAsignacion);
            ocultarBoton(btnCitas);
            ocultarBoton(btnPacientes);
            ocultarBoton(btnGestion);
            mostrarBoton(btnPortalPaciente);
        }
    }

    private void cargarVistaInicial(String rol) {
        if ("MEDICO".equals(rol)) {
            mostrarAgendaMedico();
        } else if ("PACIENTE".equals(rol)) {
            mostrarPortalPaciente();
        } else {
            mostrarInicio();
        }
    }

    private void ocultarBoton(Button btn) {
        if (btn != null) {
            btn.setVisible(false);
            btn.setManaged(false);
        }
    }

    private void mostrarBoton(Button btn) {
        if (btn != null) {
            btn.setVisible(true);
            btn.setManaged(true);
        }
    }

    private void cargarVista(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sisano/" + fxml + ".fxml"));
            Parent vista = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(vista);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error cargando la vista: " + fxml);
        }
    }

    @FXML private void mostrarInicio() { cargarVista("inicio"); }
    @FXML private void mostrarMedicos() { cargarVista("medicos"); }
    @FXML private void mostrarSalas() { cargarVista("salas"); }
    @FXML private void mostrarAsignacion() { cargarVista("asignacion"); }
    @FXML private void mostrarCitas() { cargarVista("citas"); }
    @FXML private void mostrarGestion() { cargarVista("gestion"); }
    @FXML private void mostrarPacientes() { cargarVista("pacientes"); }
    @FXML private void mostrarAgendaMedico() { cargarVista("medico_agenda"); }
    @FXML private void mostrarPortalPaciente() { cargarVista("paciente_portal"); }

    @FXML
    private void cerrarSesion() throws IOException {
        SessionManager.getInstance().logout();
        App.setRoot("login");
    }

    @FXML
    private void cambiarMiPassword() {
        Usuario actual = SessionManager.getInstance().getUsuarioActual();
        if (actual == null) return;

        javafx.scene.control.Dialog<String[]> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Cambiar mi contraseña");
        dialog.setHeaderText("Usuario: " + actual.getUsername());

        javafx.scene.control.ButtonType btnGuardar = new javafx.scene.control.ButtonType("Actualizar", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, javafx.scene.control.ButtonType.CANCEL);

        javafx.scene.control.PasswordField pfActual = new javafx.scene.control.PasswordField();
        pfActual.setPromptText("Contraseña actual");
        javafx.scene.control.PasswordField pfNueva = new javafx.scene.control.PasswordField();
        pfNueva.setPromptText("Nueva contraseña");

        javafx.scene.layout.VBox box = new javafx.scene.layout.VBox(10,
                new Label("Contraseña actual:"), pfActual,
                new Label("Nueva contraseña:"), pfNueva
        );
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> btn == btnGuardar ? new String[]{pfActual.getText(), pfNueva.getText()} : null);

        dialog.showAndWait().ifPresent(datos -> {
            String passActualHash = com.sisano.util.SecurityUtil.hashPassword(datos[0]);
            if (!passActualHash.equals(actual.getPasswordHash())) {
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, "La contraseña actual es incorrecta.").showAndWait();
                return;
            }
            if (datos[1].trim().length() < 4) {
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING, "La nueva contraseña debe tener al menos 4 caracteres.").showAndWait();
                return;
            }
            com.sisano.repository.impl.UsuarioRepositoryImpl repo = new com.sisano.repository.impl.UsuarioRepositoryImpl();
            if (repo.actualizarPassword(actual.getId(), datos[1].trim())) {
                actual.setPasswordHash(com.sisano.util.SecurityUtil.hashPassword(datos[1].trim()));
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION, "Contraseña actualizada correctamente.").showAndWait();
            }
        });
    }
}