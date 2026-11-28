package com.sisano.service.observer;

import com.sisano.model.Cita;

public interface ICitaObserver {
    void actualizar(String evento, Cita cita);
}