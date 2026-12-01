package com.sd.common.jogo_memoria.Models;

import com.sd.common.jogo_memoria.Enums.EnumIdentificaJogador;

public class Jogador {

    private final EnumIdentificaJogador identificacao;
    private int qtdAcertos;
    private int qtdErros;
    private boolean conectado;

    public Jogador(EnumIdentificaJogador identificacao) {
        this.identificacao = identificacao;
        this.qtdAcertos = 0;
        this.qtdErros = 0;
        this.conectado = true;
    }

    public EnumIdentificaJogador getIdentificacao() {
        return this.identificacao;
    }

    public int getQtdAcertos() {
        return this.qtdAcertos;
    }

    public void setQtdAcertos(int qtdAcertos) {
        this.qtdAcertos = qtdAcertos;
    }

    public int getQtdErros() {
        return this.qtdErros;
    }

    public void setQtdErros(int qtdErros) {
        this.qtdErros = qtdErros;
    }

    public boolean isConectado() {
        return this.conectado;
    }

    public void setConectado(boolean conectado) {
        this.conectado = conectado;
    }
    
    public void registrarAcerto() {
        this.qtdAcertos++;
    }

    public void registrarErro() {
        this.qtdErros++;
    }

    public int getQtdJogadas() {
        return this.qtdAcertos + this.qtdErros;
    }
}