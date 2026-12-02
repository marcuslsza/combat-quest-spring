package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public abstract class Inimigo {
    private String nome; /// Nome do inimigo.
    private int vida; /// Atributo de ataque do inimigo.
    private int dano;

}