package com.sisano.service.state;

public class FinalizadaState implements ICitaState {

    @Override
    public void registrarLlegada(CitaContext context) {
        throw new IllegalStateException("La cita ya fue FINALIZADA.");
    }

    @Override
    public void finalizar(CitaContext context) {
        throw new IllegalStateException("La cita ya se encuentra FINALIZADA.");
    }

    @Override
    public void cancelar(CitaContext context) {
        throw new IllegalStateException("No se puede cancelar una cita FINALIZADA.");
    }

    @Override
    public String getNombre() { return "FINALIZADA"; }
}