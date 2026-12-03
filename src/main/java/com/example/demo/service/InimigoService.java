package com.example.demo.service;

import com.example.demo.model.Inimigo;

public class InimigoService {
    private final Inimigo inimigoService = null;

    public Inimigo receberDano(int dano) {
        int novaVida = inimigoService.getVida() - dano;

        novaVida = Math.max(novaVida, 0);
        inimigoService.setVida(novaVida);

        return inimigoService;
    }

    public Inimigo buscarInimigo() {
        return inimigoService;
    }

    public int buscarAtq() {
        return inimigoService.getDano();
    }
}
