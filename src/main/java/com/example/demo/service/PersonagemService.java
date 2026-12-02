package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.model.Personagem;
import com.example.demo.model.Guerreiro;
import com.example.demo.model.Mago;

/**
 * PersonagemService
 * Contém a lógica principal dos métodos da classe.
 */
@Service
public class PersonagemService {

    private final Personagem personagemService = new Guerreiro("Link", 100);

    public Personagem receberDano(int dano) {

        int novaVida = personagemService.getVida() - dano;

        novaVida = Math.max(novaVida, 0);
        personagemService.setVida(novaVida);

        return personagemService;
    }

    public Personagem recuperarVida(int quantidade) {

        int novaVida = personagemService.getVida() + quantidade;

        novaVida = Math.min(novaVida, 100);
        personagemService.setVida(novaVida);

        return personagemService;
    }

    public Personagem buscarPersonagem() {
        return personagemService;
    }

    public int buscarAtaque() {
        return personagemService.getDano();
    }
}