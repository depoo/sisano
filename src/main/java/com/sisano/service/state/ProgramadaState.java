package com.sisano.service.state;

public class ProgramadaState implements ICitaState {

    @Override
    public void registrarLlegada(CitaContext context) {
        context.setEstado(new EnSalaState(), "LLEGADA_PACIENTE");
    }

    @Override
    public void finalizar(CitaContext context) {
        throw new IllegalStateException("No se puede finalizar: el paciente aún no registra su llegada (EN_SALA).");
    }

    @Override
    public void cancelar(CitaContext context) {
        context.setEstado(new CanceladaState(), "CITA_CANCELADA");
    }

    @Override
    public String getNombre() { return "PROGRAMADA"; }
}