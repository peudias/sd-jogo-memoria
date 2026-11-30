package com.sd.common.jogo_memoria.Utils;

public class Configuracao {
    private static final int PORTA_RECEPCAO_JOGADOR = 1099;
    private static final String NOME_SERVICO_RMI = "PartidaRemota";
    
    public static int getPortaRecepcaoJogador() {
        return PORTA_RECEPCAO_JOGADOR;
    }

    public static String getNomeServicoRmi() {
        return NOME_SERVICO_RMI;
    }
}