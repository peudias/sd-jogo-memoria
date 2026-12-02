package com.sd.common.jogo_memoria.Utils;

public class Configuracao {
    private static final int PORTA_RECEPCAO_JOGADOR = 1099;    
    private static final int TAMANHO_TABULEIRO = 4;
    private static final String NOME_SERVICO_RMI = "PartidaRemota";
    private static final int TEMPO_TIME_OUT_CONEXAO = 10;
    private static final int PORTA_SERVICO_RMI = 1100;
    private static final int PORTA_CALLBACK_CLIENTE = 1101;
    
    public static int getPortaRecepcaoJogador() {
        return PORTA_RECEPCAO_JOGADOR;
    }

    public static int getTamanhoTabuleiro() {
        return TAMANHO_TABULEIRO;
    }
    
    public static String getNomeServicoRmi() {
        return NOME_SERVICO_RMI;
    }
    
    public static int getTimeOutConexao() {
        return TEMPO_TIME_OUT_CONEXAO;
    }
    
    public static int getPortaCallbackCliente() {
        return PORTA_CALLBACK_CLIENTE;
    }

     public static int getPortaServicoRmi() {
        return PORTA_SERVICO_RMI;
    }
}