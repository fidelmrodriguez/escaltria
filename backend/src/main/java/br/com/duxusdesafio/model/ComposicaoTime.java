package br.com.duxusdesafio.model;

public class ComposicaoTime {
    private final Time time;
    private final Integrante integrante;

    ComposicaoTime(Time time, Integrante integrante) {
        this.time = time;
        this.integrante = integrante;
    }

    public Time getTime() {
        return time;
    }

    public Integrante getIntegrante() {
        return integrante;
    }
}
