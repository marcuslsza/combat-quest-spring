package com.example.demo.model;

public enum EstadoJogo {
    NAO_INICIADO, // Árvore ainda não foi carregada
    EM_DECISAO, // Nó de bifurcação (S, D)
    EM_COMBATE, // Nó de missão com inimigo (M)
    VITORIA, // Nó folha de vitória
    DERROTA // Nó folha de derrota ou fim alternativo (X)
}