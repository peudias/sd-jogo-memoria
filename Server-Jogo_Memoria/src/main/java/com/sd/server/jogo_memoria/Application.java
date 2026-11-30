package com.sd.server.jogo_memoria;
import com.sd.server.jogo_memoria.Controllers.PartidaController;
import com.sd.common.jogo_memoria.Interfaces.PartidaInterface;
import com.sd.common.jogo_memoria.Models.Tabuleiro;
import com.sd.common.jogo_memoria.Utils.Configuracao;
import com.sd.server.jogo_memoria.Services.ServiceTabuleiro;
import com.sd.server.jogo_memoria.Utils.Partida;

import java.rmi.RemoteException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Application {

    public static void main(String[] args) {
        Partida.tabuleiro = new Tabuleiro(4);
        Partida.serviceTabuleiro = new ServiceTabuleiro(Partida.tabuleiro);
        
        try {
            Registry registry = LocateRegistry.createRegistry(Configuracao.getPortaRecepcaoJogador());
            PartidaInterface controller = new PartidaController();
            registry.rebind(Configuracao.getNomeServicoRmi(), controller);

            System.out.println("Application():: => Servidor RMI iniciado");
            System.out.println("Application():: => Aguardando jogadores...");

        } catch (RemoteException error) {
            System.out.println("Application():: => Erro ao iniciar servidor: " + error.getMessage());
        }
    }
}
