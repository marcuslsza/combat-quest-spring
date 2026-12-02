package com.example.demo.model;

import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class Aventura {
    private int cenarioAtual; // 1, 2 ou 3
    private String nomeCenario;
    private Batalha batalhaAtual;
    private boolean aventuraConcluida;
    private Set<Integer> cenariosConcluidos;
    private boolean gameOver;

    public Aventura(int cenarioAtual, String nomeCenario, Batalha batalhaAtual) {
        this.cenarioAtual = cenarioAtual;
        this.nomeCenario = nomeCenario;
        this.batalhaAtual = batalhaAtual;
        this.aventuraConcluida = false;
        this.gameOver = false;
    }
}