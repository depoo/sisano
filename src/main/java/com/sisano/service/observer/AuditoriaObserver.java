package com.sisano.service.observer;

import com.sisano.model.Cita;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditoriaObserver implements ICitaObserver {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void actualizar(String evento, Cita cita) {
        String fecha = LocalDateTime.now().format(FMT);
        System.out.println("[AUDITORÍA - " + fecha + "] Evento: " + evento +
                " | Cita ID: " + cita.getId() + " | Nuevo Estado: " + cita.getEstado());
    }
}