package com.chatsd.sd.jogo.memoria.Front;

import com.chatsd.sd.jogo.memoria.Enums.EnumResultadoJogada;
import com.chatsd.sd.jogo.memoria.Models.Carta;
import com.chatsd.sd.jogo.memoria.Models.Tabuleiro;
import com.chatsd.sd.jogo.memoria.Services.ServiceTabuleiro;

import javax.swing.*;
import java.awt.*;

public class TabuleiroScreen extends JFrame {
    
    private final Tabuleiro tabuleiro;
    private final ServiceTabuleiro serviceTabuleiro;

    private CartaPanel[][] cartasPanel;

    private int primeiraLinha = -1;
    private int primeiraColuna = -1;
    private int segundaLinha = -1;
    private int segundaColuna = -1;
    
    private boolean aguardando = false;
 
    public TabuleiroScreen(int tamanho) {
        this.tabuleiro = new Tabuleiro(tamanho);

        this.serviceTabuleiro = new ServiceTabuleiro(tabuleiro);

        setTitle("Jogo da Memória");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        criarTabuleiroVisual();

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void criarTabuleiroVisual() {
        int tamanho = tabuleiro.getTamanho();

        JPanel painelTabuleiro = new JPanel(new GridLayout(tamanho, tamanho, 8, 8));

        painelTabuleiro.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cartasPanel = new CartaPanel[tamanho][tamanho];

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                CartaPanel cartaPanel = new CartaPanel();

                final int linha = i;
                final int coluna = j;

                cartaPanel.getBotao().addActionListener(e ->
                        selecionarCarta(linha, coluna)
                );

                cartasPanel[i][j] = cartaPanel;

                painelTabuleiro.add(cartaPanel);
            }
        }

        setContentPane(painelTabuleiro);
    }
    
    private void selecionarCarta(int linha, int coluna) {
        if (aguardando) {
            return;
        }

        Carta carta = tabuleiro.getCarta(linha, coluna);

        if (carta.isDescoberto()) {
            return;
        }
        
        if (primeiraLinha == -1) {

            primeiraLinha = linha;
            primeiraColuna = coluna;

            serviceTabuleiro.revelarCarta(linha, coluna);

            atualizarTabuleiro();

            return;
        }
        
        if (primeiraLinha == linha && primeiraColuna == coluna) {
            return;
        }

        EnumResultadoJogada resultado =
              serviceTabuleiro.jogada(
                        primeiraLinha,
                        primeiraColuna,
                        linha,
                        coluna
                );

        atualizarTabuleiro();

        if (resultado == EnumResultadoJogada.PAR_ENCONTRADO) {

            primeiraLinha = -1;
            primeiraColuna = -1;

            if (serviceTabuleiro.verificarFimDeJogo()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Parabéns! Você encontrou todas as cartas!",
                        "Fim de jogo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                System.exit(0);
            }
        } else {
            segundaLinha = linha;
            segundaColuna = coluna;

            marcarCartasErradas();

            aguardando = true;

            Timer timer = new Timer(2000, e -> {
                serviceTabuleiro.esconderCartas();

                atualizarTabuleiro();

                cartasPanel[primeiraLinha][primeiraColuna].removerDestaque();
                cartasPanel[segundaLinha][segundaColuna].removerDestaque();

                primeiraLinha = -1;
                primeiraColuna = -1;
                segundaLinha = -1;
                segundaColuna = -1;

                aguardando = false;
            });

            timer.setRepeats(false);
            timer.start();
        }
    }
    
    private void atualizarTabuleiro() {
        int tamanho = tabuleiro.getTamanho();

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {

                Carta carta = tabuleiro.getCarta(i, j);
                CartaPanel cartaPanel = cartasPanel[i][j];

                if (carta.isVisivel()) {
                    cartaPanel.mostrarValor(carta.getValue());
                } else {
                    cartaPanel.esconderValor();
                }

                if (carta.isDescoberto()) {
                    cartaPanel.marcarComoDescoberta();
                } else {
                    cartaPanel.removerDestaque();
                }
            }
        }
    }
    
    private void marcarCartasErradas() {
        cartasPanel[primeiraLinha][primeiraColuna].marcarComoErrada();
        cartasPanel[segundaLinha][segundaColuna].marcarComoErrada();
    }
}
