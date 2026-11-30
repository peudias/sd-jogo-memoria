package com.sd.client.jogo_memoria.Fronts;

import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;
import com.sd.common.jogo_memoria.Interfaces.PartidaInterface;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import com.sd.common.jogo_memoria.Models.Carta;

import java.awt.GridLayout;
import java.rmi.RemoteException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class TabuleiroScreen extends JFrame {
    
    private final PartidaInterface partida;
    
    private ResponseDto dto;
    private CartaPanel[][] cartasPanel;

    private int primeiraLinha = -1;
    private int primeiraColuna = -1;
    private int segundaLinha = -1;
    private int segundaColuna = -1;
    
    private boolean aguardando = false;
 
    public TabuleiroScreen(ResponseDto dto, PartidaInterface partida) {
        this.dto = dto;
        this.partida = partida;

        setTitle("Jogo da Memória");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        criarTabuleiroVisual();

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void criarTabuleiroVisual() {
        int tamanho = dto.getTabuleiro().length;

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

                cartaPanel.getBotao().setEnabled(dto.isPodeJogar());
                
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

        Carta carta = dto.getTabuleiro()[linha][coluna];

        if (carta.isDescoberto()) {
            return;
        }
        
        if (primeiraLinha == -1) {
            try {
                ResponseDto resposta = partida.revelarCarta(
                    linha,
                    coluna,
                    dto.getJogador()
                );

                if (resposta == null) {
                    return;
                }

                primeiraLinha = linha;
                primeiraColuna = coluna;

                this.dto = resposta;

                atualizarTabuleiro();

            } catch (RemoteException ex) {
               System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
            }

            return;
        }
        
        if (primeiraLinha == linha && primeiraColuna == coluna) {
            return;
        }
        
        EnumResultadoJogada resultado = null;
        
         try {
                ResponseDto resposta = partida.jogada(
                        primeiraLinha,
                        primeiraColuna,
                        linha,
                        coluna,
                        dto.getJogador()
                );
                
                if (resposta == null) {
                    return;
                }

               this.dto = resposta;
               
               resultado = dto.getjogadaResultado();
               
               atualizarTabuleiro();

            } catch (RemoteException ex) {
               System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
            }

        if (resultado == EnumResultadoJogada.PAR_ENCONTRADO) {
            primeiraLinha = -1;
            primeiraColuna = -1;

            try {
                if (partida.verificarFimDeJogo()) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Parabéns! Você encontrou todas as cartas!",
                        "Fim de jogo",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    System.exit(0);
                }
            } catch (RemoteException ex) {
               System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
            }
        } else {
            segundaLinha = linha;
            segundaColuna = coluna;

            marcarCartasErradas();

            aguardando = true;

            Timer timer = new Timer(2000, e -> {
                try {
                    partida.esconderCartas();
                    
                    atualizarTabuleiro();
                    
                    cartasPanel[primeiraLinha][primeiraColuna].removerDestaque();
                    cartasPanel[segundaLinha][segundaColuna].removerDestaque();
                    
                    primeiraLinha = -1;
                    primeiraColuna = -1;
                    segundaLinha = -1;
                    segundaColuna = -1;
                    
                    aguardando = false;
                } catch (RemoteException ex) {
                    System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
                }
            });

            timer.setRepeats(false);
            timer.start();
        }
    }
    
    private void atualizarTabuleiro() {
        int tamanho = dto.getTabuleiro().length;

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {

                Carta carta = dto.getTabuleiro()[i][j];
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
    
//    private void atualizarEstadoBotoes() {
//        boolean habilitar = dto.isPodeJogar() && !aguardando;
//
//        for (int i = 0; i < cartasPanel.length; i++) {
//            for (int j = 0; j < cartasPanel[i].length; j++) {
//                cartasPanel[i][j].getBotao().setEnabled(habilitar);
//            }
//        }
//    }
}

