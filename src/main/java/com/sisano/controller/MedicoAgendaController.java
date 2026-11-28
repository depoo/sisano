package com.sisano.controller;

import com.sisano.config.DatabaseConnection;
import com.sisano.config.SessionManager;
import com.sisano.model.Cita;
import com.sisano.model.Usuario;
import com.sisano.service.strategy.IProcesamientoStrategy;
import com.sisano.service.strategy.SalidaStrategy;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MedicoAgendaController {

    @FXML private TableView<CitaMedicoItem> tablaCitas;
    @FXML private Label lblPacienteNombre;
    @FXML private Label lblPacienteInfo;
    @FXML private Label lblCitaEstado;
    @FXML private TextArea txtObservaciones;

    private CitaMedicoItem citaSeleccionada;

    @FXML
    public void initialize() {
        cargarAgenda();

        tablaCitas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                mostrarDetalle(newVal);
            }
        });
    }

    @FXML
    private void cargarAgenda() {
        Usuario u = SessionManager.getInstance().getUsuarioActual();
        if (u == null || u.getIdMedico() == null) {
            mostrarAlerta("Aviso", "Este usuario no tiene un médico vinculado.");
            return;
        }

        ObservableList<CitaMedicoItem> lista = FXCollections.observableArrayList();
        String sql = "SELECT c.id_cita, c.estado, c.observaciones, " +
                "d.fecha, d.hora_inicio, s.nombre AS sala, " +
                "p.nombre AS paciente, p.dni, p.telefono, p.genero " +
                "FROM Cita c " +
                "JOIN Disponibilidad d ON c.id_disponibilidad = d.id_disponibilidad " +
                "JOIN Sala s ON d.id_sala = s.id_sala " +
                "JOIN Paciente p ON c.id_paciente = p.id_paciente " +
                "WHERE d.id_medico = ? " +
                "ORDER BY d.fecha ASC, d.hora_inicio ASC";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, u.getIdMedico());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new CitaMedicoItem(
                        rs.getInt("id_cita"),
                        rs.getDate("fecha").toString(),
                        rs.getTime("hora_inicio").toLocalTime().toString(),
                        rs.getString("sala"),
                        rs.getString("paciente"),
                        rs.getString("dni"),
                        rs.getString("telefono"),
                        rs.getString("genero"),
                        rs.getString("estado"),
                        rs.getString("observaciones")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tablaCitas.setItems(lista);
    }

    private void mostrarDetalle(CitaMedicoItem item) {
        this.citaSeleccionada = item;
        lblPacienteNombre.setText(item.getPaciente());
        String tel = item.getTelefono() != null ? item.getTelefono() : "Sin teléfono";
        String gen = "M".equals(item.getGenero()) ? "Masculino" : "Femenino";
        lblPacienteInfo.setText("DNI: " + item.getDni() + " | Tel: " + tel + " | Género: " + gen);
        lblCitaEstado.setText("Estado actual: " + item.getEstado());
        txtObservaciones.setText(item.getObservaciones() != null ? item.getObservaciones() : "");
    }

    @FXML
    private void guardarObservaciones() {
        if (citaSeleccionada == null) {
            mostrarAlerta("Aviso", "Selecciona una cita de la tabla primero.");
            return;
        }

        String sql = "UPDATE Cita SET observaciones = ? WHERE id_cita = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtObservaciones.getText());
            ps.setInt(2, citaSeleccionada.getIdCita());
            if (ps.executeUpdate() > 0) {
                mostrarAlerta("Éxito", "Diagnóstico / observaciones guardadas.");
                cargarAgenda();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo actualizar la cita.");
        }
    }

    @FXML
    private void finalizarConsulta() {
        if (citaSeleccionada == null) {
            mostrarAlerta("Aviso", "Selecciona una cita de la tabla primero.");
            return;
        }

        Cita cita = new Cita();
        cita.setId(citaSeleccionada.getIdCita());
        cita.setEstado(citaSeleccionada.getEstado()); // Importante para el patrón State

        try {
            IProcesamientoStrategy estrategia = new SalidaStrategy();
            estrategia.procesar(cita);
            mostrarAlerta(estrategia.getNombreMovimiento(),
                    "La consulta de " + citaSeleccionada.getPaciente() + " fue marcada como FINALIZADA.");
            cargarAgenda();
        } catch (IllegalStateException ex) {
            mostrarAlerta("Transición no permitida (Patrón State)", ex.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    // Clase auxiliar para mostrar las columnas en la TableView
    public static class CitaMedicoItem {
        private final int idCita;
        private final String fecha, hora, sala, paciente, dni, telefono, genero, estado, observaciones;

        public CitaMedicoItem(int idCita, String fecha, String hora, String sala, String paciente,
                              String dni, String telefono, String genero, String estado, String observaciones) {
            this.idCita = idCita;
            this.fecha = fecha;
            this.hora = hora;
            this.sala = sala;
            this.paciente = paciente;
            this.dni = dni;
            this.telefono = telefono;
            this.genero = genero;
            this.estado = estado;
            this.observaciones = observaciones;
        }

        public int getIdCita() { return idCita; }
        public String getFecha() { return fecha; }
        public String getHora() { return hora; }
        public String getSala() { return sala; }
        public String getPaciente() { return paciente; }
        public String getDni() { return dni; }
        public String getTelefono() { return telefono; }
        public String getGenero() { return genero; }
        public String getEstado() { return estado; }
        public String getObservaciones() { return observaciones; }
    }
}