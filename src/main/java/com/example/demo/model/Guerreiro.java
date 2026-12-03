package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class Guerreiro extends Personagem implements Atacar {
    int forca;

    public Guerreiro(String nome, int vida) {
        super(nome, vida);
    }

    @Override
    public String atacar() {
        return "Você desferiu um golpe com sua espada mestra e causou " + getDano() + " de dano!";
    }
}
