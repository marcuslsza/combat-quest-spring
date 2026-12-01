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
    private int defesa; /// Atributo de defesa do inimigo.
    private int ataque; /// Atributo de ataque do inimigo.
    private int energia; /// Atributo de energia do inimigo.
    // private Estado estado; /// Controla o estado da missão.
    // private Recompensa recompensa; /// Recompensa a ser fornecida pelo inimigo.
}
