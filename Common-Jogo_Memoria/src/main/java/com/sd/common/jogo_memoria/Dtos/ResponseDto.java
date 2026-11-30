package com.sd.common.jogo_memoria.dtos;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;
import com.sd.common.jogo_memoria.Models.Carta;
import java.io.Serializable;

public class ResponseDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Carta[][] tabuleiro;
    private final boolean podeJogar;
    private final EnumIdentificaJogador jogador;
    private final EnumResultadoJogada jogadaResultado;

    public ResponseDto(
        Carta[][] tabuleiro,
        boolean podeJogar,
        EnumIdentificaJogador jogador,
        EnumResultadoJogada jogadaResultado
    ) {
        this.tabuleiro = tabuleiro;
        this.podeJogar = podeJogar;
        this.jogador = jogador;
        this.jogadaResultado = jogadaResultado;
    }

    public Carta[][] getTabuleiro() {
        return tabuleiro;
    }

    public boolean isPodeJogar() {
        return podeJogar;
    }

    public EnumIdentificaJogador getJogador() {
        return jogador;
    }
    
    public EnumResultadoJogada getjogadaResultado() {
        return jogadaResultado;
    }
}