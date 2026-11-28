package com.sisano.service.state;

public class CanceladaState implements ICitaState {

    @Override
    public void registrarLlegada(CitaContext context) {
        throw new IllegalStateException("No se puede registrar llegada en una cita CANCELADA.");
    }

    @Override
    public void finalizar(CitaContext context) {
        throw new IllegalStateException("No se puede finalizar una cita CANCELADA.");
    }

    @Override
    public void cancelar(CitaContext context) {
        throw new IllegalStateException("La cita ya está CANCELADA.");
    }

    @Override
    public String getNombre() { return "CANCELADA"; }
}