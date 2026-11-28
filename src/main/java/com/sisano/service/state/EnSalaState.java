package com.sisano.service.state;

public class EnSalaState implements ICitaState {

    @Override
    public void registrarLlegada(CitaContext context) {
        throw new IllegalStateException("El paciente ya se encuentra registrado EN_SALA.");
    }

    @Override
    public void finalizar(CitaContext context) {
        context.setEstado(new FinalizadaState(), "CONSULTA_FINALIZADA");
    }

    @Override
    public void cancelar(CitaContext context) {
        throw new IllegalStateException("No se puede cancelar una cita cuando el paciente ya está EN_SALA.");
    }

    @Override
    public String getNombre() { return "EN_SALA"; }
}