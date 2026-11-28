package com.sisano.controller;

import com.sisano.config.DatabaseConnection;
import com.sisano.config.RepositoryFactory;
import com.sisano.config.SessionManager;
import com.sisano.model.Cita;
import com.sisano.model.Usuario;
import com.sisano.repository.ICitaRepository;
import com.sisano.repository.IDisponibilidadRepository;
import com.sisano.service.impl.CitaService;
import com.sisano.service.impl.NotificacionCitaDecorator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class PacientePortalController {

    @FXML private TableView<CitaPacienteItem> tablaMisCitas;
    // NUEVO: Área de texto para leer el diagnóstico de la cita seleccionada
    @FXML private TextArea txtDiagnosticoDetalle;
    @FXML private TableView<HorarioDisponibleItem> tablaDisponibles;
    @FXML private TextField txtMotivo;

    @FXML private TextField txtPerfilNombre;
    @FXML private TextField txtPerfilDni;
    @FXML private TextField txtPerfilTelefono;
    @FXML private TextField txtPerfilEmail;

    private final ICitaRepository citaRepo = RepositoryFactory.getCitaRepo();
    private final IDisponibilidadRepository disponibRepo = RepositoryFactory.getDisponibilidadRepo();
    private final NotificacionCitaDecorator citaService = new NotificacionCitaDecorator(new CitaService());

    private Integer idPacienteActual;

    @FXML
    public void initialize() {
        Usuario u = SessionManager.getInstance().getUsuarioActual();
        if (u == null || u.getIdPaciente() == null) {
            mostrarAlerta("Aviso", "Este usuario no tiene un paciente vinculado.");
            return;
        }
        this.idPacienteActual = u.getIdPaciente();

        // NUEVO: Mostrar diagnóstico al seleccionar una fila en Mis Citas
        tablaMisCitas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String obsTexto = newVal.getObservaciones();
                txtDiagnosticoDetalle.setText(
                        (obsTexto != null && !obsTexto.isBlank()) ? obsTexto : "Sin diagnóstico ni observaciones registradas aún."
                );
            }
        });

        cargarTodo();
    }

    @FXML
    private void cargarTodo() {
        cargarMisCitas();
        cargarHorariosDisponibles();
        cargarPerfil();
    }

    private void cargarMisCitas() {
        ObservableList<CitaPacienteItem> lista = FXCollections.observableArrayList();
        // CAMBIO: Traemos también c.observaciones
        String sql = "SELECT c.id_cita, c.id_disponibilidad, c.estado, c.observaciones, " +
                "d.fecha, d.hora_inicio, m.nombre AS medico, m.especialidad, s.nombre AS sala " +
                "FROM Cita c " +
                "JOIN Disponibilidad d ON c.id_disponibilidad = d.id_disponibilidad " +
                "JOIN Medico m ON d.id_medico = m.id_medico " +
                "JOIN Sala s ON d.id_sala = s.id_sala " +
                "WHERE c.id_paciente = ? " +
                "ORDER BY d.fecha DESC, d.hora_inicio ASC";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPacienteActual);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new CitaPacienteItem(
                        rs.getInt("id_cita"),
                        rs.getInt("id_disponibilidad"),
                        rs.getDate("fecha").toString(),
                        rs.getTime("hora_inicio").toLocalTime().toString(),
                        rs.getString("medico"),
                        rs.getString("especialidad"),
                        rs.getString("sala"),
                        rs.getString("estado"),
                        rs.getString("observaciones")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        tablaMisCitas.setItems(lista);
    }

    @FXML
    private void cargarHorariosDisponibles() {
        ObservableList<HorarioDisponibleItem> lista = FXCollections.observableArrayList();
        String sql = "SELECT d.id_disponibilidad, d.fecha, d.hora_inicio, " +
                "m.nombre AS medico, m.especialidad, s.nombre AS sala " +
                "FROM Disponibilidad d " +
                "JOIN Medico m ON d.id_medico = m.id_medico " +
                "JOIN Sala s ON d.id_sala = s.id_sala " +
                "WHERE d.estado IN ('ASIGNADO', 'LIBRE') " +
                "AND (d.fecha > CAST(GETDATE() AS DATE) " +
                "     OR (d.fecha = CAST(GETDATE() AS DATE) AND d.hora_inicio > CAST(GETDATE() AS TIME))) " +
                "ORDER BY d.fecha ASC, d.hora_inicio ASC";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new HorarioDisponibleItem(
                        rs.getInt("id_disponibilidad"),
                        rs.getDate("fecha").toString(),
                        rs.getTime("hora_inicio").toLocalTime().toString(),
                        rs.getString("medico"),
                        rs.getString("especialidad"),
                        rs.getString("sala")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        tablaDisponibles.setItems(lista);
    }

    private void cargarPerfil() {
        String sql = "SELECT dni, nombre, telefono, email FROM Paciente WHERE id_paciente = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPacienteActual);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtPerfilDni.setText(rs.getString("dni"));
                txtPerfilNombre.setText(rs.getString("nombre"));
                txtPerfilTelefono.setText(rs.getString("telefono"));
                txtPerfilEmail.setText(rs.getString("email"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void reservarCita() {
        HorarioDisponibleItem sel = tablaDisponibles.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta("Aviso", "Selecciona un horario disponible de la tabla.");
            return;
        }

        Cita nueva = new Cita();
        nueva.setIdAsignacion(sel.getIdDisponibilidad());
        nueva.setIdPaciente(idPacienteActual);
        nueva.setObservaciones(txtMotivo.getText().trim().isEmpty() ? "Reserva desde portal paciente" : txtMotivo.getText().trim());

        if (citaService.agendarCita(nueva)) {
            txtMotivo.clear();
            cargarTodo();
        } else {
            mostrarAlerta("Error", "No se pudo reservar el horario seleccionado.");
        }
    }

    @FXML
    private void cancelarCita() {
        CitaPacienteItem sel = tablaMisCitas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta("Aviso", "Selecciona una cita de tu lista para cancelar.");
            return;
        }
        if ("FINALIZADA".equals(sel.getEstado())) {
            mostrarAlerta("Aviso", "No puedes cancelar una cita que ya fue finalizada.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que deseas cancelar tu cita del " + sel.getFecha() + " a las " + sel.getHora() + "?");
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (citaRepo.eliminar(sel.getIdCita())) {
                disponibRepo.actualizarEstado(sel.getIdDisponibilidad(), "LIBRE");
                mostrarAlerta("Éxito", "Cita cancelada. El horario quedó disponible nuevamente.");
                txtDiagnosticoDetalle.clear();
                cargarTodo();
            }
        }
    }

    @FXML
    private void actualizarPerfil() {
        String sql = "UPDATE Paciente SET telefono = ?, email = ? WHERE id_paciente = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtPerfilTelefono.getText().trim());
            ps.setString(2, txtPerfilEmail.getText().trim());
            ps.setInt(3, idPacienteActual);
            if (ps.executeUpdate() > 0) {
                mostrarAlerta("Éxito", "Datos de contacto actualizados correctamente.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudieron actualizar los datos.");
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    public static class CitaPacienteItem {
        private final int idCita, idDisponibilidad;
        private final String fecha, hora, medico, especialidad, sala, estado, observaciones;

        public CitaPacienteItem(int idCita, int idDisponibilidad, String fecha, String hora,
                                String medico, String especialidad, String sala, String estado, String observaciones) {
            this.idCita = idCita;
            this.idDisponibilidad = idDisponibilidad;
            this.fecha = fecha;
            this.hora = hora;
            this.medico = medico;
            this.especialidad = especialidad;
            this.sala = sala;
            this.estado = estado;
            this.observaciones = observaciones;
        }

        public int getIdCita() { return idCita; }
        public int getIdDisponibilidad() { return idDisponibilidad; }
        public String getFecha() { return fecha; }
        public String getHora() { return hora; }
        public String getMedico() { return medico; }
        public String getEspecialidad() { return especialidad; }
        public String getSala() { return sala; }
        public String getEstado() { return estado; }
        public String getObservaciones() { return observaciones; }
    }

    public static class HorarioDisponibleItem {
        private final int idDisponibilidad;
        private final String fecha, hora, medico, especialidad, sala;

        public HorarioDisponibleItem(int idDisponibilidad, String fecha, String hora,
                                     String medico, String especialidad, String sala) {
            this.idDisponibilidad = idDisponibilidad;
            this.fecha = fecha;
            this.hora = hora;
            this.medico = medico;
            this.especialidad = especialidad;
            this.sala = sala;
        }

        public int getIdDisponibilidad() { return idDisponibilidad; }
        public String getFecha() { return fecha; }
        public String getHora() { return hora; }
        public String getMedico() { return medico; }
        public String getEspecialidad() { return especialidad; }
        public String getSala() { return sala; }
    }
}