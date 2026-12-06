
package com.chatsd.sd.jogo.memoria.Models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tabuleiro {

    private Carta[][] tabuleiro;
    private int tamanho;

    public Tabuleiro(int tamanho) {
        if (tamanho <= 0) {
            throw new IllegalArgumentException("O tamanho deve ser maior que zero.");
        }

        this.tamanho = tamanho;
        this.tabuleiro = new Carta[tamanho][tamanho];

        gerarTabuleiro();
    }

    private void gerarTabuleiro() {
        int totalCasas = tamanho * tamanho;
        int totalPares = totalCasas / 2;

        List<Integer> cartas = new ArrayList<>();

        // Cada valor é inserido duas vezes para garantir
        // a formação dos pares necessários para a partida.

        for (int i = 1; i <= totalPares; i++) {
            cartas.add(i);
            cartas.add(i);
        }

        if (totalCasas % 2 != 0) {
            cartas.add(0);
        }

        // Embaralha as cartas para evitar posições previsíveis
        // e permitir diferentes combinações a cada partida.
        Collections.shuffle(cartas);

        int indice = 0;

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                tabuleiro[i][j] = new Carta(cartas.get(indice++));
            }
        }
    }
    
    public Carta getCarta(int linha, int coluna) {
        return tabuleiro[linha][coluna];
    }

    public int getTamanho() {
        return tamanho;
    }

    public void toPrint() {
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {

                Carta carta = getCarta(i, j);

                if (carta.isVisivel()) {
                    System.out.printf("%4d", carta.getValue());
                } else {
                    System.out.printf("%4s", "*");
                }
            }

            System.out.println();
        }
    }
}
