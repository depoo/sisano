package com.sisano.service.state;

public interface ICitaState {
    void registrarLlegada(CitaContext context);
    void finalizar(CitaContext context);
    void cancelar(CitaContext context);
    String getNombre();
}