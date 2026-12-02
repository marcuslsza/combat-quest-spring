package com.example.demo.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Batalha {
    private Personagem personagem;
    private Inimigo inimigo;
    private String mensagemUltimoTurno;
    private boolean encerrada;

    public Batalha(Personagem personagem, Inimigo inimigo) {
        this.personagem = personagem;
        this.inimigo = inimigo;
        this.mensagemUltimoTurno = "A batalha começou contra " + inimigo.getNome() + "!";
        this.encerrada = false;
    }
}