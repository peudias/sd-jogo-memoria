package com.sd.client.jogo_memoria.Callbacks;

import com.sd.client.jogo_memoria.Fronts.TabuleiroScreen;
import com.sd.common.jogo_memoria.Interfaces.ClienteCallbackInterface;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import javax.swing.SwingUtilities;

public class ClienteCallback extends UnicastRemoteObject implements ClienteCallbackInterface {
    
    private TabuleiroScreen tabuleiroScreen;
    private ResponseDto atualizacaoPendente;

    public ClienteCallback() throws RemoteException {
        super();
    }
    
    public synchronized void setTabuleiroScreen(TabuleiroScreen tabuleiroScreen) {
        this.tabuleiroScreen = tabuleiroScreen;

        if (atualizacaoPendente != null) {
            tabuleiroScreen.atualizarPartida(atualizacaoPendente);
            atualizacaoPendente = null;
        }
    }

    @Override
    public void notificar(String mensagem) throws RemoteException {
        System.out.println("Server-Jogo_Memoria():: => " + mensagem);
    }
    
    @Override
    public synchronized void atualizarPartida(ResponseDto dto) throws RemoteException {
        System.out.println("ClienteCallback():: => Atualização recebida");

        if (tabuleiroScreen == null) {
            atualizacaoPendente = dto;
            return;
        }

        SwingUtilities.invokeLater(() -> {
            tabuleiroScreen.atualizarPartida(dto);
        });
    } 
    
}

