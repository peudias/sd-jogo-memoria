package com.sd.server.jogo_memoria.Controllers;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;
import com.sd.common.jogo_memoria.Interfaces.ClienteCallbackInterface;
import com.sd.common.jogo_memoria.Interfaces.PartidaInterface;
import com.sd.common.jogo_memoria.Models.Jogador;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import com.sd.server.jogo_memoria.Utils.Partida;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class PartidaController extends UnicastRemoteObject implements PartidaInterface {
    
    private ClienteCallbackInterface callbackPlayerUm;
    private ClienteCallbackInterface callbackPlayerDois;

    public PartidaController() throws RemoteException {
        super();
    }

    @Override
    public synchronized ResponseDto entrarNaPartida(ClienteCallbackInterface callback) throws RemoteException {
        if (Partida.player_um == null) {
            Partida.player_um = new Jogador(EnumIdentificaJogador.JOGADOR_1);
            callbackPlayerUm = callback;

            System.out.println("PartidaController():: => Jogador 1 conectado");

            callbackPlayerUm.notificar("PartidaController():: => Jogador 1 entrou na partida");

            return gerarResponseDto(EnumIdentificaJogador.JOGADOR_1, null);
        }

        if (Partida.player_dois == null) {
            Partida.player_dois = new Jogador(EnumIdentificaJogador.JOGADOR_2);
            callbackPlayerDois = callback;

            System.out.println("PartidaController():: => Jogador 2 conectado");

            callbackPlayerDois.notificar("PartidaController():: => Jogador 2 entrou na partida");

            System.out.println("PartidaController():: => Partida iniciada");

            System.out.println("PartidaController():: => Vez do " + Partida.jogadorDaVez);
            
            callbackPlayerUm.atualizarPartida(
                gerarResponseDto(EnumIdentificaJogador.JOGADOR_1,null)
            );

            return gerarResponseDto(EnumIdentificaJogador.JOGADOR_2, null);
        }

        System.out.println("PartidaController():: => Conexão recusada. Partida lotada");

        callback.notificar("PartidaController():: => A partida já está lotada");

        return null;
    }
    
    @Override
    public synchronized ResponseDto revelarCarta(int linha, int coluna, EnumIdentificaJogador jogador) throws RemoteException {
        if (!podeJogar(jogador)) {
            System.out.println("PartidaController():: => Jogador sem permissão para jogar");
            return null;
        }

        Partida.serviceTabuleiro.revelarCarta(linha, coluna);

        atualizarAdversario(jogador, null);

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
    public synchronized ResponseDto esconderCartas(EnumIdentificaJogador jogador) throws RemoteException {
        if (jogador == null || !jogador.equals(Partida.jogadorDaVez) || !Partida.aguardandoOcultarCartas) {
            return null;
        }

        Partida.serviceTabuleiro.esconderCartas();

        alternarTurno();

        Partida.aguardandoOcultarCartas = false;

        atualizarAdversario(jogador, null);

        return gerarResponseDto(jogador, null);
    }
    
    @Override
    public synchronized ResponseDto jogada(int primeiraLinha, int primeiraColuna, int segundaLinha, int segundaColuna, EnumIdentificaJogador jogador) throws RemoteException {
        if (!podeJogar(jogador)) {
            return null;
        }

        Jogador jogadorAtual = jogador.equals(EnumIdentificaJogador.JOGADOR_1) ? Partida.player_um : Partida.player_dois;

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

        if (Partida.serviceTabuleiro.verificarFimDeJogo()) {
            EnumIdentificaJogador vencedor = identificarVencedor();

            System.out.println("PartidaController():: => Partida encerrada");
            System.out.println("PartidaController():: => Resultado: " + (vencedor == null ? "EMPATE" : vencedor));
        }

        atualizarAdversario(jogador, resultado);

        return gerarResponseDto(jogador, resultado);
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
            vencedor
        );
    }
    
    private void atualizarAdversario(EnumIdentificaJogador jogador, EnumResultadoJogada resultado) {
        try {
            if (jogador.equals(EnumIdentificaJogador.JOGADOR_1) && callbackPlayerDois != null) {
                callbackPlayerDois.atualizarPartida(
                    gerarResponseDto(EnumIdentificaJogador.JOGADOR_2, resultado)
                );
            } else if (jogador.equals(EnumIdentificaJogador.JOGADOR_2) && callbackPlayerUm != null) {
                callbackPlayerUm.atualizarPartida(
                    gerarResponseDto(EnumIdentificaJogador.JOGADOR_1, resultado)
                );
            }
        } catch (RemoteException error) {
            System.out.println("PartidaController():: => Erro ao atualizar adversário: " + error.getMessage());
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
}