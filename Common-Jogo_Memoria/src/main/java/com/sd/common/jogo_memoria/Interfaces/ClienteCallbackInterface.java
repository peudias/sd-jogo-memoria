package com.sd.common.jogo_memoria.Interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClienteCallbackInterface extends Remote {

    void notificar(String mensagem) throws RemoteException;   
}