package com.sd.client.jogo_memoria.Fronts;

import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;
import com.sd.common.jogo_memoria.Interfaces.PartidaInterface;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import com.sd.common.jogo_memoria.Models.Carta;
import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import java.awt.GridLayout;
import java.rmi.RemoteException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

public class TabuleiroScreen extends JFrame {
    
    private final PartidaInterface partida;
    private boolean partidaEncerrada = false;
    private ResponseDto dto;
    private CartaPanel[][] cartasPanel;
    private int primeiraLinha = -1;
    private int primeiraColuna = -1;
    private int segundaLinha = -1;
    private int segundaColuna = -1;
    private boolean aguardando = false;
    private final UUID sessao;
    private final EnumIdentificaJogador jogador;
    private final ScheduledExecutorService monitorConexao = Executors.newSingleThreadScheduledExecutor();
    
    public TabuleiroScreen(ResponseDto dto, PartidaInterface partida) {
        this.dto = dto;
        this.partida = partida;

        this.sessao = dto.getSessao();
        this.jogador = dto.getJogador();

        setTitle("Jogo da Memória");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sairDaPartida();
            }
        });

        criarTabuleiroVisual();
        atualizarTabuleiro();

        pack();
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        iniciarHeartbeat();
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
        if (aguardando || partidaEncerrada || !dto.isPodeJogar()) {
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
                    jogador,
                    sessao
                );

                if (resposta == null) {
                    return;
                }

                primeiraLinha = linha;
                primeiraColuna = coluna;

                atualizarPartida(resposta);
            } catch (RemoteException ex) {
                System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
                encerrarPorDesconexao("Não foi possível comunicar com o servidor");
            }

            return;
        }

        if (primeiraLinha == linha && primeiraColuna == coluna) {
            return;
        }

        try {
            ResponseDto resposta = partida.jogada(
                primeiraLinha,
                primeiraColuna,
                linha,
                coluna,
                jogador,
                sessao
            );

            if (resposta == null) {
                return;
            }

            atualizarPartida(resposta);

            if (partidaEncerrada) {
                return;
            }

            EnumResultadoJogada resultado = resposta.getjogadaResultado();

            if (resultado == EnumResultadoJogada.PAR_ENCONTRADO) {
                primeiraLinha = -1;
                primeiraColuna = -1;
            } else if (resultado.equals(EnumResultadoJogada.PAR_NAO_ENCONTRADO)) {
                segundaLinha = linha;
                segundaColuna = coluna;

                marcarCartasErradas();

                aguardando = true;

                atualizarEstadoBotoes();

                Timer timer = new Timer(2000, e -> {
                    if (partidaEncerrada) {
                        return;
                    }
                    try {
                        ResponseDto respostaOcultacao = partida.esconderCartas(
                            jogador,
                            sessao
                        );

                        if (respostaOcultacao == null) {
                            System.out.println("TabuleiroScreen():: => Ocultação não autorizada");
                            return;
                        }

                        primeiraLinha = -1;
                        primeiraColuna = -1;
                        segundaLinha = -1;
                        segundaColuna = -1;
                        aguardando = false;

                        atualizarPartida(respostaOcultacao);
                    } catch (RemoteException ex) {
                        System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
                        encerrarPorDesconexao("Não foi possível comunicar com o servidor");
                    }
                });

                timer.setRepeats(false);
                timer.start();
            }
        } catch (RemoteException ex) {
            System.out.println("TabuleiroScreen():: => Error: " + ex.getMessage());
            encerrarPorDesconexao("Não foi possível comunicar com o servidor");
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
        
        setTitle(
            dto.getJogador()
            + " | J1: " + dto.getAcertosJogadorUm()
            + " | J2: " + dto.getAcertosJogadorDois()
            + (dto.isFimDeJogo()
                ? " | Partida encerrada"
                : dto.isPodeJogar()
                    ? " | Sua vez de jogar"
                    : " | Aguarde o outro jogador")
        );
        
        atualizarEstadoBotoes();
    }
    
    private void marcarCartasErradas() {
        cartasPanel[primeiraLinha][primeiraColuna].marcarComoErrada();
        cartasPanel[segundaLinha][segundaColuna].marcarComoErrada();
    }
    
   private void atualizarEstadoBotoes() {
        boolean habilitar = dto.isPodeJogar() && !aguardando && !partidaEncerrada && !dto.isFimDeJogo();

        for (int i = 0; i < cartasPanel.length; i++) {
            for (int j = 0; j < cartasPanel[i].length; j++) {
                Carta carta = dto.getTabuleiro()[i][j];

                cartasPanel[i][j].getBotao().setEnabled(
                    habilitar && !carta.isDescoberto()
                );
            }
        }
    }
    
    public void atualizarPartida(ResponseDto dto) {
        if (dto == null || partidaEncerrada) {
            return;
        }

        this.dto = dto;
        atualizarTabuleiro();

        if (dto.isFimDeJogo()) {
            exibirResultadoFinal();
        }
    }
    
    private void exibirResultadoFinal() {
        if (partidaEncerrada) {
            return;
        }

        partidaEncerrada = true;
        monitorConexao.shutdownNow();
        atualizarEstadoBotoes();
        EnumIdentificaJogador vencedor = dto.getVencedor();
        String mensagem;

        if (vencedor == null) {
            mensagem = "A partida terminou empatada!";
        } else if (vencedor == dto.getJogador()) {
            mensagem = "Parabéns! Você venceu a partida!";
        } else {
            mensagem = "Você perdeu a partida!";
        }

        mensagem += "\n\nVencedor: " + (vencedor == null ? "EMPATE" : vencedor);
        mensagem += "\n\n========== JOGADOR 1 ==========";
        mensagem += "\nJogadas: " + dto.getJogadasJogadorUm();
        mensagem += "\nAcertos: " + dto.getAcertosJogadorUm();
        mensagem += "\nErros: " + dto.getErrosJogadorUm();
        mensagem += "\n\n========== JOGADOR 2 ==========";
        mensagem += "\nJogadas: " + dto.getJogadasJogadorDois();
        mensagem += "\nAcertos: " + dto.getAcertosJogadorDois();
        mensagem += "\nErros: " + dto.getErrosJogadorDois();

        JOptionPane.showMessageDialog(
            this,
            mensagem,
            "Resultado Final",
            JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
        System.exit(0);
    }
    
    private void iniciarHeartbeat() {
        monitorConexao.scheduleWithFixedDelay(() -> {
            try {
                boolean conectado = partida.heartbeat(jogador, sessao);
                if (!conectado) {
                    SwingUtilities.invokeLater(() -> encerrarPorDesconexao(
                        "A sessão da partida foi encerrada."
                    ));
                }
            } catch (RemoteException error) {
                SwingUtilities.invokeLater(() -> encerrarPorDesconexao(
                    "A conexão com o servidor foi perdida."
                ));
            }
        }, 0, 2, TimeUnit.SECONDS);
    }
    
    
    public void encerrarPorDesconexao(String mensagem) {
        if (partidaEncerrada) {
            return;
        }

        partidaEncerrada = true;
        monitorConexao.shutdownNow();
        atualizarEstadoBotoes();

        JOptionPane.showMessageDialog(
            this,
            mensagem,
            "Partida Encerrada",
            JOptionPane.WARNING_MESSAGE
        );

        dispose();
        System.exit(0);
    }
    
    private void sairDaPartida() {
        if (partidaEncerrada) {
            return;
        }

        partidaEncerrada = true;
        monitorConexao.shutdownNow();
        atualizarEstadoBotoes();

        Thread threadSaida = new Thread(() -> {
            try {
                partida.sairDaPartida(jogador, sessao);
            } catch (RemoteException error) {
                System.out.println("TabuleiroScreen():: => Erro ao informar saída: " + error.getMessage());
            } finally {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                        this,
                        "A partida foi encerrada pela sua saída.",
                        "Partida Encerrada",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    dispose();
                    System.exit(0);
                });
            }
        });
        threadSaida.start();
    }
}

