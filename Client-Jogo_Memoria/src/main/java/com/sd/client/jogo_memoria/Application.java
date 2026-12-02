package com.sd.client.jogo_memoria;

import com.sd.client.jogo_memoria.Callbacks.ClienteCallback;
import com.sd.client.jogo_memoria.Fronts.TabuleiroScreen;

import com.sd.common.jogo_memoria.Interfaces.PartidaInterface;
import com.sd.common.jogo_memoria.Utils.Configuracao;
import com.sd.common.jogo_memoria.dtos.ResponseDto;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.SwingUtilities;

public class Application {

    public static void main(String[] args) {

        try {
            String ipServidor = args.length > 0 ? args[0] : "localhost";
            System.out.println("Application():: => Conectando ao servidor: " + ipServidor);

            Registry registry = LocateRegistry.getRegistry(
                ipServidor,
                Configuracao.getPortaRecepcaoJogador()
            );

            PartidaInterface partida = (PartidaInterface)
                    registry.lookup(Configuracao.getNomeServicoRmi());

            ClienteCallback callback = new ClienteCallback();

            ResponseDto resultado =
                    partida.entrarNaPartida(callback);

            if(resultado != null){
                System.out.println("Application::() => " + resultado.getJogador());
                SwingUtilities.invokeLater(() -> {
                    TabuleiroScreen tabuleiroScreen = new TabuleiroScreen(resultado, partida);
                    callback.setTabuleiroScreen(tabuleiroScreen);
                    tabuleiroScreen.setVisible(true);
                });
            } else {
                System.out.println("Application():: => Conexão recusada. Encerrando cliente...");
                System.exit(0);
            }


        } catch (NotBoundException | RemoteException error) {

            System.out.println(
                "Application():: => Erro: " + error.getMessage()
            );
        }
    }
}