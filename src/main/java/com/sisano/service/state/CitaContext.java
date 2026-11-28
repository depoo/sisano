package com.sisano.service.state;

import com.sisano.model.Cita;
import com.sisano.service.observer.CitaEventManager;

public class CitaContext {

    private final Cita cita;
    private ICitaState estadoActual;

    public CitaContext(Cita cita) {
        this.cita = cita;
        this.estadoActual = resolverEstado(cita.getEstado());
    }

    private ICitaState resolverEstado(String estado) {
        if (estado == null) return new ProgramadaState();
        switch (estado.toUpperCase()) {
            case "EN_SALA":    return new EnSalaState();
            case "FINALIZADA": return new FinalizadaState();
            case "CANCELADA":  return new CanceladaState();
            default:           return new ProgramadaState();
        }
    }

    public void setEstado(ICitaState nuevoEstado, String evento) {
        this.estadoActual = nuevoEstado;
        this.cita.setEstado(nuevoEstado.getNombre());
        // Dispara el patrón Observer automáticamente en cada transición
        CitaEventManager.getInstance().notificar(evento, this.cita);
    }

    public void registrarLlegada() { estadoActual.registrarLlegada(this); }
    public void finalizar()        { estadoActual.finalizar(this); }
    public void cancelar()         { estadoActual.cancelar(this); }

    public Cita getCita() { return cita; }
    public String getNombreEstado() { return estadoActual.getNombre(); }
}