package com.sisano.repository.impl;

import com.sisano.config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspecialidadRepositoryImpl {

    public List<String> listarNombres() {
        List<String> lista = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT nombre FROM Especialidad ORDER BY nombre");
            while(rs.next()) {
                lista.add(rs.getString("nombre"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean guardar(String nombre) {
        try (Connection con = DatabaseConnection.getInstance().getConnection()) {
            PreparedStatement check = con.prepareStatement("SELECT COUNT(*) FROM Especialidad WHERE nombre = ?");
            check.setString(1, nombre);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) return false;

            PreparedStatement ps = con.prepareStatement("INSERT INTO Especialidad (nombre) VALUES (?)");
            ps.setString(1, nombre);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // NUEVO: Elimina una especialidad solo si ningún médico la está usando
    public boolean eliminar(String nombre) {
        String sqlCheck = "SELECT COUNT(*) FROM Medico WHERE especialidad = ?";
        String sqlDelete = "DELETE FROM Especialidad WHERE nombre = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection()) {
            try (PreparedStatement check = con.prepareStatement(sqlCheck)) {
                check.setString(1, nombre);
                ResultSet rs = check.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sqlDelete)) {
                ps.setString(1, nombre);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}