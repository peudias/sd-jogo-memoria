package com.sd.client.jogo_memoria.Callbacks;

import com.sd.client.jogo_memoria.Fronts.TabuleiroScreen;
import com.sd.common.jogo_memoria.Interfaces.ClienteCallbackInterface;
import com.sd.common.jogo_memoria.Utils.Configuracao;
import com.sd.common.jogo_memoria.dtos.ResponseDto;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import javax.swing.SwingUtilities;

public class ClienteCallback extends UnicastRemoteObject implements ClienteCallbackInterface {

    private TabuleiroScreen tabuleiroScreen;
    private ResponseDto atualizacaoPendente;
    private String encerramentoPendente;

    public ClienteCallback() throws RemoteException {
        super(Configuracao.getPortaCallbackCliente());
    }

    public synchronized void setTabuleiroScreen(TabuleiroScreen tabuleiroScreen) {
        this.tabuleiroScreen = tabuleiroScreen;

        if (atualizacaoPendente != null) {
            tabuleiroScreen.atualizarPartida(atualizacaoPendente);
            atualizacaoPendente = null;
        }
        
        if (encerramentoPendente != null) {
            String mensagem = encerramentoPendente;
            encerramentoPendente = null;
            SwingUtilities.invokeLater(() -> tabuleiroScreen.encerrarPorDesconexao(mensagem));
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

        SwingUtilities.invokeLater(() -> tabuleiroScreen.atualizarPartida(dto));
    }

    @Override
    public synchronized void encerrarPartida(String mensagem) throws RemoteException {
        System.out.println("ClienteCallback():: => " + mensagem);

        if (tabuleiroScreen == null) {
            encerramentoPendente = mensagem;
            return;
        }

        SwingUtilities.invokeLater(() -> tabuleiroScreen.encerrarPorDesconexao(mensagem)        );
    }
}
