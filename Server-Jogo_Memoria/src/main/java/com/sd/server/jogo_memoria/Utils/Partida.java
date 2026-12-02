package com.sd.server.jogo_memoria.Utils;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.Models.Jogador;
import com.sd.common.jogo_memoria.Models.Tabuleiro;
import com.sd.common.jogo_memoria.Utils.Configuracao;
import com.sd.server.jogo_memoria.Services.ServiceTabuleiro;

public class Partida {

    public static Jogador player_um = null;
    public static Jogador player_dois = null;

    public static Tabuleiro tabuleiro;
    public static ServiceTabuleiro serviceTabuleiro;

    public static EnumIdentificaJogador jogadorDaVez = EnumIdentificaJogador.JOGADOR_1;

    public static boolean aguardandoOcultarCartas = false;
    
    public static void reiniciarPartida() {
        player_um = null;
        player_dois = null;
        jogadorDaVez = EnumIdentificaJogador.JOGADOR_1;
        aguardandoOcultarCartas = false;
        tabuleiro = new Tabuleiro(Configuracao.getTamanhoTabuleiro());
        serviceTabuleiro = new ServiceTabuleiro(tabuleiro);

        System.out.println("Partida():: => Estado da partida reiniciado");
    }
}