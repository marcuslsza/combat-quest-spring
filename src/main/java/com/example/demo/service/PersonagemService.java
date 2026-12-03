package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.model.Personagem;

import jakarta.annotation.PostConstruct;

import com.example.demo.exception.ItemIndisponivelException;
import com.example.demo.model.Guerreiro;
import com.example.demo.model.Item;
import com.example.demo.model.Mago;

/**
 * PersonagemService
 * Contém a lógica principal dos métodos da classe.
 */
@Service
public class PersonagemService {

    private final Personagem personagemService = new Guerreiro("Link", 100);

    @PostConstruct
    public void init() {
        reiniciarInventario();
    }

    public void reiniciarInventario() {
        personagemService.getInventario().clear();
        personagemService.getInventario().add(new Item("Poção de Cura", "CURA", 20));
        personagemService.getInventario().add(new Item("Poção de Cura", "CURA", 20));
    }

    public Item usarPocaoCura() {
        Item pocao = personagemService.getInventario().stream()
                .filter(item -> "CURA".equalsIgnoreCase(item.getTipo()))
                .findFirst()
                .orElseThrow(() -> new ItemIndisponivelException("Você não possui mais poções de cura no inventário!"));

        personagemService.getInventario().remove(pocao);
        recuperarVida(pocao.getCura());
        return pocao;
    }

    public void prepararNovoJogo() {
        personagemService.setVida(100);
        if (personagemService instanceof Guerreiro guerreiro) {
            guerreiro.setForca(15);
            guerreiro.setDano(25);
        } else {
            personagemService.setDano(10);
        }
        reiniciarInventario();
    }

    public void equiparArma(Item arma) {
        personagemService.getInventario().add(arma);
        personagemService.setDano(personagemService.getDano() + arma.getBonusDano());
        if (personagemService instanceof Guerreiro guerreiro) {
            guerreiro.setForca(guerreiro.getForca() + arma.getBonusDano());
        }
    }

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