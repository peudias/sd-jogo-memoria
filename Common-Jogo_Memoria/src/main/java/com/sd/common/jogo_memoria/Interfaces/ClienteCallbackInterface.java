package com.sd.common.jogo_memoria.Interfaces;

import com.sd.common.jogo_memoria.dtos.ResponseDto;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClienteCallbackInterface extends Remote {

    void notificar(String mensagem) throws RemoteException;   

    void atualizarPartida(ResponseDto dto) throws RemoteException;
    
    void encerrarPartida(String mensagem) throws RemoteException;
    
}