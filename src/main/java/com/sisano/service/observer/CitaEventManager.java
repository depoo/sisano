package com.sisano.service.observer;

import com.sisano.model.Cita;
import java.util.ArrayList;
import java.util.List;

public class CitaEventManager {

    private static CitaEventManager instance;
    private final List<ICitaObserver> observadores = new ArrayList<>();

    private CitaEventManager() {
        // Registramos los observadores por defecto al iniciar
        suscribir(new AuditoriaObserver());
        suscribir(new NotificacionObserver());
    }

    public static synchronized CitaEventManager getInstance() {
        if (instance == null) {
            instance = new CitaEventManager();
        }
        return instance;
    }

    public void suscribir(ICitaObserver observer) {
        observadores.add(observer);
    }

    public void desuscribir(ICitaObserver observer) {
        observadores.remove(observer);
    }

    public void notificar(String evento, Cita cita) {
        for (ICitaObserver obs : observadores) {
            obs.actualizar(evento, cita);
        }
    }
}