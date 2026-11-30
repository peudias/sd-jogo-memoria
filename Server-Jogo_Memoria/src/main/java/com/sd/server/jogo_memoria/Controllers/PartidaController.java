package com.sd.server.jogo_memoria.Controllers;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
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

            Partida.player_um = new Jogador(
                EnumIdentificaJogador.JOGADOR_1
            );

            callbackPlayerUm = callback;

            System.out.println("PartidaController():: => Jogador 1 conectado");
            callbackPlayerUm.notificar("PartidaController():: => Jogador 1 entrou na partida!");

            return new ResponseDto(
                Partida.tabuleiro.getTabuleiro(),
                true,
                EnumIdentificaJogador.JOGADOR_1,
                null
            );
        }

        if (Partida.player_dois == null) {

            Partida.player_dois = new Jogador(
                EnumIdentificaJogador.JOGADOR_2
            );

            callbackPlayerDois = callback;

            System.out.println("PartidaController():: => Jogador 2 conectado");
            callbackPlayerDois.notificar("PartidaController():: => Jogador 2 entrou na partida!");

            return new ResponseDto(
                Partida.tabuleiro.getTabuleiro(),
                false,
                EnumIdentificaJogador.JOGADOR_2,
                null
            );
        }

        return null;
    }
    
    @Override
    public synchronized ResponseDto revelarCarta(int linha, int coluna, EnumIdentificaJogador jogador) throws RemoteException {
        if (jogador == null || Partida.tabuleiro == null) {
            return null;
        }

        Jogador jogadorAtual = jogador == EnumIdentificaJogador.JOGADOR_1
            ? Partida.player_um
            : Partida.player_dois;

        if (jogadorAtual == null || !jogadorAtual.isConectado()) {
            return null;
        }

        Partida.serviceTabuleiro.revelarCarta(linha, coluna);

        return new ResponseDto(
            Partida.tabuleiro.getTabuleiro(),
            true,
            jogador,
            null
        );
    }
    
    @Override
    public synchronized boolean verificarFimDeJogo() throws RemoteException {
        if (Partida.serviceTabuleiro == null) {
            return false;
        }
        return Partida.serviceTabuleiro.verificarFimDeJogo();
    }
    
    @Override
    public synchronized void esconderCartas() throws RemoteException {

        if (Partida.serviceTabuleiro == null) {
            return;
        }

        Partida.serviceTabuleiro.esconderCartas();
    }
    
    @Override
    public synchronized ResponseDto jogada(int primeiraLinha, int primeiraColuna, int segundaLinha, int segundaColuna, EnumIdentificaJogador jogador) throws RemoteException {
        if (jogador == null || Partida.serviceTabuleiro == null) {
            return null;
        }

        Jogador jogadorAtual = jogador == EnumIdentificaJogador.JOGADOR_1
                ? Partida.player_um
                : Partida.player_dois;

        if (jogadorAtual == null || !jogadorAtual.isConectado()) {
            return null;
        }

        return new ResponseDto(
                Partida.tabuleiro.getTabuleiro(),
                true,
                jogador,
                Partida.serviceTabuleiro.jogada(
                    primeiraLinha,
                    primeiraColuna,
                    segundaLinha,
                    segundaColuna
                )
        );
    }
}