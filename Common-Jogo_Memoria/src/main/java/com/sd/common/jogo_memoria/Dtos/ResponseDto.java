package com.sd.common.jogo_memoria.dtos;

import java.util.UUID;
import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;
import com.sd.common.jogo_memoria.Enums.EnumResultadoJogada;
import com.sd.common.jogo_memoria.Models.Carta;
import java.io.Serializable;

public class ResponseDto implements Serializable {

    private static final long serialVersionUID = 1L;
    private final UUID sessao;
    private final Carta[][] tabuleiro;
    private final boolean podeJogar;
    private final EnumIdentificaJogador jogador;
    private final EnumResultadoJogada jogadaResultado;

    private final int acertosJogadorUm;
    private final int errosJogadorUm;

    private final int acertosJogadorDois;
    private final int errosJogadorDois;

    private final boolean fimDeJogo;
    private final EnumIdentificaJogador vencedor;

    public ResponseDto(
            Carta[][] tabuleiro,
            boolean podeJogar,
            EnumIdentificaJogador jogador,
            EnumResultadoJogada jogadaResultado,
            int acertosJogadorUm,
            int errosJogadorUm,
            int acertosJogadorDois,
            int errosJogadorDois,
            boolean fimDeJogo,
            EnumIdentificaJogador vencedor,
            UUID sessao
    ) {
        this.sessao = sessao;
        this.tabuleiro = tabuleiro;
        this.podeJogar = podeJogar;
        this.jogador = jogador;
        this.jogadaResultado = jogadaResultado;
        this.acertosJogadorUm = acertosJogadorUm;
        this.errosJogadorUm = errosJogadorUm;
        this.acertosJogadorDois = acertosJogadorDois;
        this.errosJogadorDois = errosJogadorDois;
        this.fimDeJogo = fimDeJogo;
        this.vencedor = vencedor;
    }
    
    public UUID getSessao() {
        return sessao;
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

    public int getAcertosJogadorUm() {
        return acertosJogadorUm;
    }

    public int getErrosJogadorUm() {
        return errosJogadorUm;
    }

    public int getJogadasJogadorUm() {
        return acertosJogadorUm + errosJogadorUm;
    }

    public int getAcertosJogadorDois() {
        return acertosJogadorDois;
    }

    public int getErrosJogadorDois() {
        return errosJogadorDois;
    }

    public int getJogadasJogadorDois() {
        return acertosJogadorDois + errosJogadorDois;
    }

    public boolean isFimDeJogo() {
        return fimDeJogo;
    }

    public EnumIdentificaJogador getVencedor() {
        return vencedor;
    }
}
