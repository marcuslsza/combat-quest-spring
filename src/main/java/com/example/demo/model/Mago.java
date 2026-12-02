package com.example.demo.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Mago extends Personagem implements Atacar {
    int magia;

    public Mago(String nome, int vida) {
        super(nome, vida);
    }

    @Override
    public String atacar() {
        return "Você propagou uma chama ardente mágica e causou " + getDano() + " de dano!";
    }
}
