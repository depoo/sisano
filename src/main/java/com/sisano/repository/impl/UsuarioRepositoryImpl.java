package com.sisano.repository.impl;

import com.sisano.config.DatabaseConnection;
import com.sisano.model.Usuario;
import com.sisano.repository.IUsuarioRepository;
import com.sisano.util.SecurityUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepositoryImpl implements IUsuarioRepository {

    private Integer getNullableInt(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("rol"),
                rs.getString("nombre_completo"),
                getNullableInt(rs, "id_medico"),
                getNullableInt(rs, "id_paciente")
        );
    }

    @Override
    public Usuario validarLogin(String user, String pass) {
        String sql = "SELECT * FROM Usuario WHERE username = ? AND password_hash = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, SecurityUtil.hashPassword(pass));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapearUsuario(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Usuario buscarPorUsername(String username) {
        String sql = "SELECT * FROM Usuario WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapearUsuario(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean actualizarPassword(int idUsuario, String nuevaPassPlana) {
        String sql = "UPDATE Usuario SET password_hash = ? WHERE id_usuario = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, SecurityUtil.hashPassword(nuevaPassPlana));
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuario";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean guardar(Usuario u) {
        String sql = "INSERT INTO Usuario (username, password_hash, rol, nombre_completo, id_medico, id_paciente) VALUES (?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, SecurityUtil.hashPassword(u.getPasswordHash()));
            ps.setString(3, u.getRol());
            ps.setString(4, u.getNombreCompleto());
            if (u.getIdMedico() != null) ps.setInt(5, u.getIdMedico()); else ps.setNull(5, Types.INTEGER);
            if (u.getIdPaciente() != null) ps.setInt(6, u.getIdPaciente()); else ps.setNull(6, Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizar(Usuario u) {
        String sql = "UPDATE Usuario SET username=?, password_hash=?, rol=?, nombre_completo=?, id_medico=?, id_paciente=? WHERE id_usuario=?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String passFinal = u.getPasswordHash();
            if (passFinal != null && passFinal.length() != 64) {
                passFinal = SecurityUtil.hashPassword(passFinal);
            }
            ps.setString(1, u.getUsername());
            ps.setString(2, passFinal);
            ps.setString(3, u.getRol());
            ps.setString(4, u.getNombreCompleto());
            if (u.getIdMedico() != null) ps.setInt(5, u.getIdMedico()); else ps.setNull(5, Types.INTEGER);
            if (u.getIdPaciente() != null) ps.setInt(6, u.getIdPaciente()); else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Usuario WHERE id_usuario=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}