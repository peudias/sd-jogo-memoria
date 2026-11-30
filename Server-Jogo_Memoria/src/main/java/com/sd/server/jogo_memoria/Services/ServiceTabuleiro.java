package com.sd.server.jogo_memoria.Services;

import com.sd.common.jogo_memoria.Models.Carta;
import com.sd.common.jogo_memoria.Models.Tabuleiro;
import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;

public class ServiceTabuleiro {

    private final Tabuleiro tabuleiro;
    private final ServiceCarta serviceCarta;

    public ServiceTabuleiro(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
        this.serviceCarta = new ServiceCarta();
    }

    public void revelarCarta(int linha, int coluna) {
        validarCoordenadas(linha, coluna);

        Carta carta = tabuleiro.getCarta(linha, coluna);

        serviceCarta.revelarCarta(carta);
    }
    
    public EnumResultadoJogada jogada(
            int linha1, int coluna1,
            int linha2, int coluna2
    ) {

        validarCoordenadas(linha1, coluna1);
        validarCoordenadas(linha2, coluna2);

        if (linha1 == linha2 && coluna1 == coluna2) {
            throw new IllegalArgumentException(
                    "ServiceTabuleiro():: => Não é permitido selecionar a mesma carta duas vezes."
            );
        }

        Carta carta1 = tabuleiro.getCarta(linha1, coluna1);
        Carta carta2 = tabuleiro.getCarta(linha2, coluna2);

        if (carta1.isDescoberto() || carta2.isDescoberto()) {
            throw new IllegalArgumentException(
                    "ServiceTabuleiro():: => Uma ou mais cartas já foram descobertas."
            );
        }
        
        serviceCarta.revelarCarta(carta1);
        serviceCarta.revelarCarta(carta2);
        
        if (carta1.getValue() == carta2.getValue()
                && !carta1.isCoringa()
                && !carta2.isCoringa()) {

            serviceCarta.descobrirCarta(carta1);
            serviceCarta.descobrirCarta(carta2);

            return EnumResultadoJogada.PAR_ENCONTRADO;
        }

        return EnumResultadoJogada.PAR_NAO_ENCONTRADO;
    }

    public void esconderCartas() {

        int tamanho = tabuleiro.getTamanho();

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {

                Carta carta = tabuleiro.getCarta(i, j);

                if (!carta.isDescoberto()) {
                    serviceCarta.esconderCarta(carta);
                }
            }
        }
    }

    public boolean verificarFimDeJogo() {

        int tamanho = tabuleiro.getTamanho();

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {

                Carta carta = tabuleiro.getCarta(i, j);

                if (!carta.isCoringa() && !carta.isDescoberto()) {
                    return false;
                }
            }
        }

        return true;
    }

    private void validarCoordenadas(int linha, int coluna) {

        int tamanho = tabuleiro.getTamanho();

        if (linha < 0 || linha >= tamanho ||
                coluna < 0 || coluna >= tamanho) {

            throw new IllegalArgumentException(
                    "ServiceTabuleiro():: => Coordenadas inválidas."
            );
        }
    }

    public void toPrint() {
        tabuleiro.toPrint();
    }
}
