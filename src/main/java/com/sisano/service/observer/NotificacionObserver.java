package com.sisano.service.observer;

import com.sisano.model.Cita;

public class NotificacionObserver implements ICitaObserver {

    @Override
    public void actualizar(String evento, Cita cita) {
        System.out.println("[NOTIFICACIÓN AUTOMÁTICA] Se envió alerta por evento '" + evento +
                "' para la Cita #" + cita.getId() + " (Estado: " + cita.getEstado() + ")");
    }
}