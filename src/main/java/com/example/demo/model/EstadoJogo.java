package com.example.demo.model;

public enum EstadoJogo {
    NAO_INICIADO, // Árvore ainda não foi carregada
    EM_DECISAO, // Nó de bifurcação
    EM_COMBATE, // Nó de missão com inimigo
    VITORIA, // Venceu no combate OU escolheu ir para a esquerda
    DERROTA // Perdeu no combate OU escolheu ir para a direita
}