package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Personagem
 */
@Data
@NoArgsConstructor
// @AllArgsConstructor
@Getter
@Setter // Já vão nos dar os getters e setters dos atributos da classe sem precisar
        // implementar.
public abstract class Personagem {
    private String nome;
    private int vida;
    private int dano = 10;

    public Personagem(String n, int v) {
        this.nome = n;
        this.vida = v;
    }

    public abstract String atacar();
}