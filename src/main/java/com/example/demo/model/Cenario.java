package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Cenario {
    private String nome;
    private String descricao;
    private Inimigo inimigo;
    private boolean vitoria;
    private EstadoJogo estado;

    @JsonIgnore
    private Cenario esquerda;

    @JsonIgnore
    private Cenario direita;

    public Cenario(String nome, String descricao, Inimigo inimigo, Cenario esquerda, Cenario direita) {
        this.nome = nome;
        this.descricao = descricao;
        this.inimigo = inimigo;
        this.vitoria = false;
        this.estado = EstadoJogo.NAO_INICIADO;
        this.esquerda = esquerda;
        this.direita = direita;
    }

    public boolean isFolha() {
        return esquerda == null && direita == null;
    }

    public void entra_decisao() {
        if (this.estado == EstadoJogo.NAO_INICIADO) {
            this.estado = EstadoJogo.EM_DECISAO;
        } else {
            throw new IllegalStateException("Decisão já iniciada ou finalizada.");
        }
    }

    public void escolhe_direita() {
        if (this.estado == EstadoJogo.EM_DECISAO) {
            this.estado = EstadoJogo.VITORIA;
        } else {
            throw new IllegalStateException("Não há decisão em andamento.");
        }
    }

    public void escolhe_esquerda() {
        if (this.estado == EstadoJogo.EM_DECISAO) {
            this.estado = EstadoJogo.DERROTA;
        } else {
            throw new IllegalStateException("Não há decisão em andamento.");
        }
    }

    public void entra_combate() {
        if (this.estado == EstadoJogo.NAO_INICIADO) {
            this.estado = EstadoJogo.EM_COMBATE;
        } else {
            throw new IllegalStateException("Combate já iniciado ou finalizado.");
        }
    }

    public void agora_perdeu() {
        if (this.estado == EstadoJogo.EM_COMBATE) {
            this.estado = EstadoJogo.DERROTA;
        } else {
            throw new IllegalStateException("Não há combate em andamento.");
        }
    }

    public void agora_venceu() {
        if (this.estado == EstadoJogo.EM_COMBATE) {
            this.estado = EstadoJogo.VITORIA;
        } else {
            throw new IllegalStateException("Não há combate em andamento.");
        }
    }

    // Getters
    public String get_nome() {
        return nome;
    };

    public String get_desc() {
        return descricao;
    };

    public Inimigo get_inimigo() {
        return inimigo;
    };

    public boolean get_vitoria() {
        return vitoria;
    };

    public EstadoJogo get_estado() {
        return estado;
    };

    public Cenario get_no_esq() {
        return esquerda;
    };

    public Cenario get_no_dir() {
        return direita;
    };

    public String get_op_esq() {
        return esquerda.getNome();
    };

    public String get_op_dir() {
        return direita.getNome();
    };
}
