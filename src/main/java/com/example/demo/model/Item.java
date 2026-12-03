package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    private String nome;
    private String tipo;
    private int cura;
    private int bonusDano;

    public Item(String nome, String tipo, int cura) {
        this.nome = nome;
        this.tipo = tipo;
        this.cura = cura;
        this.bonusDano = 0;
    }
}