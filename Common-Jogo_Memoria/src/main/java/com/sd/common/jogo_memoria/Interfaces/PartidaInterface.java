package com.sd.common.jogo_memoria.Interfaces;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.UUID;

public interface PartidaInterface extends Remote {

    ResponseDto entrarNaPartida(ClienteCallbackInterface callback) throws RemoteException;
    
    ResponseDto revelarCarta(int linha, int coluna, EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;
     
    boolean verificarFimDeJogo() throws RemoteException;
     
    ResponseDto esconderCartas(EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;
    
    ResponseDto jogada(int primeiraLinha, int primeiraColuna, int segundaLinha, int segundaColuna, EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;

    void sairDaPartida(EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;

    boolean heartbeat(EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;
    
}