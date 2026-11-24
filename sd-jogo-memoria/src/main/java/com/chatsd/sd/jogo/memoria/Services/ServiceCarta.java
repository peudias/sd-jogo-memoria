package com.chatsd.sd.jogo.memoria.Services;

import com.chatsd.sd.jogo.memoria.Models.Carta;

public class ServiceCarta {

    public void revelarCarta(Carta carta) {
        if (carta == null || carta.isDescoberto()) {
            return;
        }

        carta.setVisivel(true);
    }

    public void esconderCarta(Carta carta) {
        if (carta == null || carta.isDescoberto()) {
            return;
        }

        carta.setVisivel(false);
    }

    public void descobrirCarta(Carta carta) {
        if (carta == null) {
            return;
        }

        carta.setDescoberto(true);
        carta.setVisivel(true);
    }
}
