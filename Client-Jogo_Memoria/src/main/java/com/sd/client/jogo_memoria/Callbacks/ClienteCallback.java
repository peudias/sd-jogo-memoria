package com.sd.client.jogo_memoria.Callbacks;

import com.sd.common.jogo_memoria.Interfaces.ClienteCallbackInterface;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClienteCallback extends UnicastRemoteObject implements ClienteCallbackInterface {

    public ClienteCallback() throws RemoteException {
        super();
    }

    @Override
    public void notificar(String mensagem) throws RemoteException {
        System.out.println("Server-Jogo_Memoria():: => " + mensagem);
    }
}

