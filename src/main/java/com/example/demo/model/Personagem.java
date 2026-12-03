package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;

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
@Getter
@Setter
public abstract class Personagem {
    private String nome;
    private int vida;
    private int dano = 10;
    private List<Item> inventario = new ArrayList<>();

    public Personagem(String n, int v) {
        this.nome = n;
        this.vida = v;
    }

    public abstract String atacar();
}