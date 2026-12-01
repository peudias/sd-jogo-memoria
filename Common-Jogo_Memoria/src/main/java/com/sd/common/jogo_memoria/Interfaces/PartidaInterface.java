package com.sd.common.jogo_memoria.Interfaces;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface PartidaInterface extends Remote {

    ResponseDto entrarNaPartida(ClienteCallbackInterface callback) throws RemoteException;
    
    ResponseDto revelarCarta(int linha, int coluna, EnumIdentificaJogador jogador) throws RemoteException;
     
    boolean verificarFimDeJogo() throws RemoteException;
     
    ResponseDto esconderCartas(EnumIdentificaJogador jogador) throws RemoteException;
    
    ResponseDto jogada(int primeiraLinha, int primeiraColuna, int segundaLinha, int segundaColuna, EnumIdentificaJogador jogador) throws RemoteException;
}