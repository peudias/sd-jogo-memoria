package com.sd.common.jogo_memoria.Models;

import java.io.Serializable;

public class Carta implements Serializable {

    private static final long serialVersionUID = 1L;

    private int value;
    private boolean descoberto;
    private boolean coringa;
    private boolean visivel;

    public Carta(int value) {
        this.value = value;
        this.descoberto = false;
        this.coringa = value == 0;
        this.visivel = false;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
        this.coringa = value == 0;
    }

    public boolean isDescoberto() {
        return descoberto;
    }

    public void setDescoberto(boolean descoberto) {
        this.descoberto = descoberto;
    }

    public boolean isCoringa() {
        return coringa;
    }

    public boolean isVisivel() {
        return visivel;
    }

    public void setVisivel(boolean visivel) {
        this.visivel = visivel;
    }
}

