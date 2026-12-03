package com.example.demo.model;

import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class Aventura {
    private Cenario cenarioAtual;
    private String mensagem;
    private Batalha batalhaAtual;
    private boolean aventuraConcluida;
    private boolean gameOver;

    public Aventura(Cenario cenarioAtual, Batalha batalhaAtual, String mensagem) {
        this.cenarioAtual = cenarioAtual;
        this.batalhaAtual = batalhaAtual;
        this.mensagem = mensagem;
        this.aventuraConcluida = false;
        this.gameOver = false;
    }
}