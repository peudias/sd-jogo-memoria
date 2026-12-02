package com.sd.server.jogo_memoria.Controllers;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;
import com.sd.common.jogo_memoria.Interfaces.ClienteCallbackInterface;
import com.sd.common.jogo_memoria.Interfaces.PartidaInterface;
import com.sd.common.jogo_memoria.Models.Jogador;
import com.sd.common.jogo_memoria.Utils.Configuracao;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import com.sd.server.jogo_memoria.Utils.Partida;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class PartidaController extends UnicastRemoteObject implements PartidaInterface {
    
    private ClienteCallbackInterface callbackPlayerUm;
    private ClienteCallbackInterface callbackPlayerDois;
    private UUID sessaoPlayerUm;
    private UUID sessaoPlayerDois;
    private long ultimoHeartbeatPlayerUm;
    private long ultimoHeartbeatPlayerDois;
    private static final long TIMEOUT_CONEXAO = TimeUnit.SECONDS.toNanos(Configuracao.getTimeOutConexao());
    private final ScheduledExecutorService monitorConexao = Executors.newSingleThreadScheduledExecutor();

    public PartidaController() throws RemoteException {
        super(Configuracao.getPortaServicoRmi());
        
        monitorConexao.scheduleAtFixedRate(
            this::verificarConexoes,
            2,
            2,
            TimeUnit.SECONDS
        );
    }

    @Override
    public synchronized ResponseDto entrarNaPartida(ClienteCallbackInterface callback) throws RemoteException {
        if (callback == null) {
            return null;
        }

        if (Partida.player_um == null) {
            Partida.player_um = new Jogador(EnumIdentificaJogador.JOGADOR_1);
            callbackPlayerUm = callback;
            sessaoPlayerUm = UUID.randomUUID();
            ultimoHeartbeatPlayerUm = System.nanoTime();

            System.out.println("PartidaController():: => Jogador 1 conectado");

            try {
                callbackPlayerUm.notificar("PartidaController():: => Jogador 1 entrou na partida");
            } catch (RemoteException error) {
                encerrarPorDesconexao(EnumIdentificaJogador.JOGADOR_1);
                return null;
            }

            return gerarResponseDto(EnumIdentificaJogador.JOGADOR_1, null);
        }

        if (Partida.player_dois == null) {
            Partida.player_dois = new Jogador(EnumIdentificaJogador.JOGADOR_2);
            callbackPlayerDois = callback;
            sessaoPlayerDois = UUID.randomUUID();
            ultimoHeartbeatPlayerDois = System.nanoTime();

            System.out.println("PartidaController():: => Jogador 2 conectado");

            try {
                callbackPlayerDois.notificar("PartidaController():: => Jogador 2 entrou na partida");
            } catch (RemoteException error) {
                encerrarPorDesconexao(EnumIdentificaJogador.JOGADOR_2);
                return null;
            }

            try {
                callbackPlayerUm.atualizarPartida(gerarResponseDto(
                    EnumIdentificaJogador.JOGADOR_1,
                    null
                ));
            } catch (RemoteException error) {
                encerrarPorDesconexao(EnumIdentificaJogador.JOGADOR_1);
                return null;
            }

            System.out.println("PartidaController():: => Partida iniciada");
            System.out.println("PartidaController():: => Vez do " + Partida.jogadorDaVez);

            return gerarResponseDto(
                EnumIdentificaJogador.JOGADOR_2,
                null
            );
        }

        System.out.println("PartidaController():: => Conexão recusada. Partida lotada");
        callback.notificar("PartidaController():: => A partida já está lotada");

        return null;
    }
    
    @Override
    public synchronized ResponseDto revelarCarta(int linha, int coluna, EnumIdentificaJogador jogador, UUID sessao) throws RemoteException {
        if (!sessaoValida(jogador, sessao) || !podeJogar(jogador)) {
            return null;
        }

        Partida.serviceTabuleiro.revelarCarta(linha, coluna);

        if (!atualizarAdversario(jogador, null)) {
            return null;
        }
        
        return gerarResponseDto(jogador, null);
    }
    
    @Override
    public synchronized boolean verificarFimDeJogo() throws RemoteException {
        if (Partida.serviceTabuleiro == null) {
            return false;
        }
        return Partida.serviceTabuleiro.verificarFimDeJogo();
    }
    
    @Override
    public synchronized ResponseDto esconderCartas(EnumIdentificaJogador jogador, UUID sessao) throws RemoteException {
        if (!sessaoValida(jogador, sessao) || jogador != Partida.jogadorDaVez || !Partida.aguardandoOcultarCartas) {
            return null;
        }

        Partida.serviceTabuleiro.esconderCartas();

        alternarTurno();

        Partida.aguardandoOcultarCartas = false;

        if (!atualizarAdversario(jogador, null)) {
            return null;
        }

        return gerarResponseDto(jogador, null);
    }
    
    @Override
    public synchronized ResponseDto jogada(int primeiraLinha, int primeiraColuna, int segundaLinha, int segundaColuna, EnumIdentificaJogador jogador, UUID sessao) throws RemoteException {
        if (!sessaoValida(jogador, sessao) || !podeJogar(jogador)) {
            return null;
        }

        Jogador jogadorAtual = jogador == EnumIdentificaJogador.JOGADOR_1 ? Partida.player_um : Partida.player_dois;

        EnumResultadoJogada resultado = Partida.serviceTabuleiro.jogada(
            primeiraLinha,
            primeiraColuna,
            segundaLinha,
            segundaColuna
        );

        if (resultado.equals(EnumResultadoJogada.PAR_ENCONTRADO)) {
            jogadorAtual.registrarAcerto();
        } else if (resultado.equals(EnumResultadoJogada.PAR_NAO_ENCONTRADO)) {
            jogadorAtual.registrarErro();
            Partida.aguardandoOcultarCartas = true;
        }

        System.out.println("PartidaController():: => " + jogador
            + " | Jogadas: " + jogadorAtual.getQtdJogadas()
            + " | Acertos: " + jogadorAtual.getQtdAcertos()
            + " | Erros: " + jogadorAtual.getQtdErros()
        );

        ResponseDto resposta = gerarResponseDto(jogador, resultado);

        if (resposta.isFimDeJogo()) {
            System.out.println("PartidaController():: => Partida encerrada");
            System.out.println("PartidaController():: => Resultado: " + (resposta.getVencedor() == null ? "EMPATE" : resposta.getVencedor())
            );

            EnumIdentificaJogador adversario = jogador.equals(EnumIdentificaJogador.JOGADOR_1) ? EnumIdentificaJogador.JOGADOR_2 : EnumIdentificaJogador.JOGADOR_1;

            ClienteCallbackInterface callback = adversario.equals(EnumIdentificaJogador.JOGADOR_1) ? callbackPlayerUm : callbackPlayerDois;

            try {
                if (callback != null) {
                    callback.atualizarPartida(gerarResponseDto(adversario, resultado));
                }
            } catch (RemoteException error) {
                System.out.println("PartidaController():: => Não foi possível enviar o resultado ao adversário");
            } finally {
                limparPartida();
            }

            return resposta;
        }

        if (!atualizarAdversario(jogador, resultado)) {
            return null;
        }

        return resposta;
    }
    
    @Override
    public synchronized void sairDaPartida(EnumIdentificaJogador jogador, UUID sessao) throws RemoteException {
        if (!sessaoValida(jogador, sessao)) {
            return;
        }

        System.out.println("PartidaController():: => " + jogador + " saiu da partida");
        encerrarPorDesconexao(jogador);
    }
    
    @Override
    public synchronized boolean heartbeat(EnumIdentificaJogador jogador, UUID sessao) throws RemoteException {
        if (!sessaoValida(jogador, sessao)) {
            return false;
        }
        
        if (jogador == EnumIdentificaJogador.JOGADOR_1) {
            ultimoHeartbeatPlayerUm = System.nanoTime();
        } else {
            ultimoHeartbeatPlayerDois = System.nanoTime();
        }
        
        return true;
    }
    
    private boolean partidaIniciada() {
        return Partida.player_um != null
            && Partida.player_dois != null
            && Partida.player_um.isConectado()
            && Partida.player_dois.isConectado();
    }

    private boolean podeJogar(EnumIdentificaJogador jogador) {
        return jogador != null
            && partidaIniciada()
            && Partida.jogadorDaVez.equals(jogador)
            && !Partida.aguardandoOcultarCartas
            && !Partida.serviceTabuleiro.verificarFimDeJogo();
    }

    private void alternarTurno() {
        Partida.jogadorDaVez =
            Partida.jogadorDaVez.equals(EnumIdentificaJogador.JOGADOR_1) 
                ? EnumIdentificaJogador.JOGADOR_2
                : EnumIdentificaJogador.JOGADOR_1;

        System.out.println("PartidaController():: => Vez do " + Partida.jogadorDaVez);
    }
    
    private ResponseDto gerarResponseDto(EnumIdentificaJogador jogador, EnumResultadoJogada resultado) {
        boolean fimDeJogo = partidaIniciada() && Partida.serviceTabuleiro.verificarFimDeJogo();
        EnumIdentificaJogador vencedor = fimDeJogo ? identificarVencedor() : null;
        int acertosJogadorUm = Partida.player_um != null ? Partida.player_um.getQtdAcertos() : 0;
        int errosJogadorUm = Partida.player_um != null ? Partida.player_um.getQtdErros() : 0;
        int acertosJogadorDois = Partida.player_dois != null ? Partida.player_dois.getQtdAcertos() : 0;
        int errosJogadorDois = Partida.player_dois != null ? Partida.player_dois.getQtdErros() : 0;
        UUID sessao = jogador == EnumIdentificaJogador.JOGADOR_1 ? sessaoPlayerUm : sessaoPlayerDois;

        return new ResponseDto(
            Partida.tabuleiro.getTabuleiro(),
            podeJogar(jogador),
            jogador,
            resultado,
            acertosJogadorUm,
            errosJogadorUm,
            acertosJogadorDois,
            errosJogadorDois,
            fimDeJogo,
            vencedor,
            sessao
        );
    }
    
    private boolean atualizarAdversario(EnumIdentificaJogador jogador, EnumResultadoJogada resultado) {
        EnumIdentificaJogador adversario = jogador.equals(EnumIdentificaJogador.JOGADOR_1)
                ? EnumIdentificaJogador.JOGADOR_2
                : EnumIdentificaJogador.JOGADOR_1;

        ClienteCallbackInterface callback = adversario.equals(EnumIdentificaJogador.JOGADOR_1)
                ? callbackPlayerUm
                : callbackPlayerDois;

        try {
            if (callback == null) {
                encerrarPorDesconexao(adversario);
                return false;
            }

            callback.atualizarPartida(gerarResponseDto(adversario, resultado));
            return true;

        } catch (RemoteException error) {
            encerrarPorDesconexao(adversario);
            return false;
        }
    }
    
    private EnumIdentificaJogador identificarVencedor() {
        int acertosJogadorUm = Partida.player_um.getQtdAcertos();
        int acertosJogadorDois = Partida.player_dois.getQtdAcertos();

        if (acertosJogadorUm > acertosJogadorDois) {
            return EnumIdentificaJogador.JOGADOR_1;
        }

        if (acertosJogadorDois > acertosJogadorUm) {
            return EnumIdentificaJogador.JOGADOR_2;
        }

        return null;
    }
    
    private boolean sessaoValida(EnumIdentificaJogador jogador, UUID sessao) {
        if (jogador == null || sessao == null) {
            return false;
        }

        if (jogador.equals(EnumIdentificaJogador.JOGADOR_1)) {
            return Partida.player_um != null && sessao.equals(sessaoPlayerUm);
        }

        return Partida.player_dois != null && sessao.equals(sessaoPlayerDois);
    }
    
    private void limparPartida() {
        callbackPlayerUm = null;
        callbackPlayerDois = null;
        sessaoPlayerUm = null;
        sessaoPlayerDois = null;
        ultimoHeartbeatPlayerUm = 0;
        ultimoHeartbeatPlayerDois = 0;
        Partida.reiniciarPartida();
        System.out.println("PartidaController():: => Aguardando novos jogadores...");
    }

    private void encerrarPorDesconexao(EnumIdentificaJogador jogador) {
        if (Partida.player_um == null && Partida.player_dois == null) {
            return;
        }

        String mensagem = "A partida foi encerrada por perda de conexão do " + jogador;
        System.out.println("PartidaController():: => " + mensagem);
        
        try {
            notificarEncerramento(callbackPlayerUm, mensagem);
            notificarEncerramento(callbackPlayerDois, mensagem);
        } finally {
            limparPartida();
        }
    }

    private void notificarEncerramento(ClienteCallbackInterface callback, String mensagem) {
        if (callback == null) {
            return;
        }

        try {
            callback.encerrarPartida(mensagem);
        } catch (RemoteException error) {
            System.out.println("PartidaController():: => Não foi possível notificar um cliente desconectado");
        }
    }
    
    private synchronized void verificarConexoes() {
        long agora = System.nanoTime();

        if (Partida.player_um != null && agora - ultimoHeartbeatPlayerUm >= TIMEOUT_CONEXAO) {
            encerrarPorDesconexao(EnumIdentificaJogador.JOGADOR_1);
            return;
        }

        if (Partida.player_dois != null && agora - ultimoHeartbeatPlayerDois >= TIMEOUT_CONEXAO) {
            encerrarPorDesconexao(EnumIdentificaJogador.JOGADOR_2);
        }
    }
}