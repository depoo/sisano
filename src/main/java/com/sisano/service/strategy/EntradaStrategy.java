package com.sisano.service.strategy;

import com.sisano.config.DatabaseConnection;
import com.sisano.model.Cita;
import com.sisano.service.state.CitaContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EntradaStrategy implements IProcesamientoStrategy {

    @Override
    public void procesar(Cita cita) {
        // 1. State valida la transición y dispara Observer automáticamente
        CitaContext context = new CitaContext(cita);
        context.registrarLlegada();

        // 2. Persiste el nuevo estado en SQL Server
        String sql = "UPDATE Cita SET estado = ? WHERE id_cita = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cita.getEstado());
            ps.setInt(2, cita.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getNombreMovimiento() {
        return "Registro de Llegada (Entrada)";
    }
}