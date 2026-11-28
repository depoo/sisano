package com.sisano.controller;

import com.sisano.App;
import com.sisano.config.SessionManager;
import com.sisano.model.Usuario;
import com.sisano.repository.IUsuarioRepository;
import com.sisano.repository.impl.UsuarioRepositoryImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.sisano.util.SecurityUtil;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import java.util.Optional;

public class LoginController {

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Label lblError;

    private IUsuarioRepository usuarioRepo = new UsuarioRepositoryImpl();
    private static final String CLAVE_MAESTRA_ADMIN = "SISANO-MASTER-2026";

    @FXML
    private void handleLogin() {
        try {
            // Intentar login
            Usuario u = usuarioRepo.validarLogin(txtUser.getText(), txtPass.getText());
            
            if (u != null) {
                if (!verificarCodigo2FA(u.getUsername())) {
                    new Alert(Alert.AlertType.ERROR, "Código 2FA incorrecto. Acceso denegado.").showAndWait();
                    return;
                }

                SessionManager.getInstance().login(u);
                System.out.println("Login exitoso: " + u.getRol());
                App.setRoot("dashboard"); 
            } else {
                lblError.setText("Usuario o contraseña incorrectos.");
            }
        } catch (Exception e) {
            // Si la base de datos no conecta, mostramos alerta
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Conexión");
            alert.setHeaderText("No se pudo conectar a la Base de Datos");
            alert.setContentText("Probleemas de coneccion.\n\nDetalle: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }



    private boolean verificarCodigo2FA(String username) {
        String codigo = SecurityUtil.generarCodigo2FA();
        System.out.println("[2FA - SIMULACIÓN SMS/EMAIL] Código para " + username + ": " + codigo);

        Alert aviso = new Alert(Alert.AlertType.INFORMATION);
        aviso.setTitle("Verificación en Dos Pasos (2FA)");
        aviso.setHeaderText("Código enviado a tu correo / SMS registrado");
        aviso.setContentText("Tu código de verificación SISANO es: " + codigo + "\n\n(Simulación para entorno local)");
        aviso.showAndWait();

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Verificación en Dos Pasos");
        dialog.setHeaderText("Ingresa el código de 6 dígitos");
        dialog.setContentText("Código:");

        Optional<String> ingresado = dialog.showAndWait();
        return ingresado.isPresent() && ingresado.get().trim().equals(codigo);
    }

    @FXML
    private void recuperarPassword() {
        TextInputDialog userDialog = new TextInputDialog();
        userDialog.setTitle("Recuperar Contraseña");
        userDialog.setHeaderText("Restablecimiento de acceso");
        userDialog.setContentText("Ingresa tu usuario (o DNI si eres paciente):");

        Optional<String> userOpt = userDialog.showAndWait();
        if (userOpt.isEmpty() || userOpt.get().trim().isEmpty()) return;

        UsuarioRepositoryImpl repo = new UsuarioRepositoryImpl();
        Usuario u = repo.buscarPorUsername(userOpt.get().trim());

        if (u == null) {
            new Alert(Alert.AlertType.ERROR, "No se encontró ninguna cuenta con ese usuario.").showAndWait();
            return;
        }

        // Personal interno debe pedir el restablecimiento al Admin
        if ("MEDICO".equals(u.getRol()) || "SECRETARIO".equals(u.getRol())) {
            new Alert(Alert.AlertType.WARNING,
                    "Por política de seguridad, el personal interno (" + u.getRol() +
                            ") debe solicitar el restablecimiento de contraseña al Administrador del Sistema.").showAndWait();
            return;
        }

        // Si es ADMIN, exigir Clave Maestra de emergencia
        if ("ADMIN".equals(u.getRol())) {
            TextInputDialog masterDialog = new TextInputDialog();
            masterDialog.setTitle("Recuperación de Administrador");
            masterDialog.setHeaderText("Acceso de emergencia");
            masterDialog.setContentText("Ingresa la Clave Maestra del sistema:");

            Optional<String> masterOpt = masterDialog.showAndWait();
            if (masterOpt.isEmpty() || !CLAVE_MAESTRA_ADMIN.equals(masterOpt.get().trim())) {
                new Alert(Alert.AlertType.ERROR, "Clave Maestra incorrecta. Operación cancelada.").showAndWait();
                return;
            }
        }

        // Verificación en dos pasos (2FA) para Paciente y Admin
        if (!verificarCodigo2FA(u.getUsername())) {
            new Alert(Alert.AlertType.ERROR, "Código de verificación incorrecto.").showAndWait();
            return;
        }

        TextInputDialog passDialog = new TextInputDialog();
        passDialog.setTitle("Nueva Contraseña");
        passDialog.setHeaderText("Identidad verificada para: " + u.getUsername());
        passDialog.setContentText("Escribe tu nueva contraseña:");

        passDialog.showAndWait().ifPresent(nuevaPass -> {
            if (nuevaPass.trim().length() < 4) {
                new Alert(Alert.AlertType.WARNING, "La contraseña debe tener al menos 4 caracteres.").showAndWait();
                return;
            }
            if (repo.actualizarPassword(u.getId(), nuevaPass.trim())) {
                new Alert(Alert.AlertType.INFORMATION, "Contraseña actualizada y encriptada. Ya puedes iniciar sesión.").showAndWait();
            }
        });
    }

}