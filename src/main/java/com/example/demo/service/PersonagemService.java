package com.example.demo.service;

import com.example.demo.exception.ItemIndisponivelException;
import com.example.demo.exception.PersonagemInexistenteException;
import com.example.demo.model.Guerreiro;
import com.example.demo.model.Item;
import com.example.demo.model.Mago;
import com.example.demo.model.Personagem;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PersonagemService {

    private final List<Personagem> personagens = new ArrayList<>(List.of(
            new Guerreiro("Link", 100),
            new Mago("Merlin", 80)));

    private Personagem personagemAtivo = personagens.get(0);

    @PostConstruct
    public void init() {
        prepararNovoJogo();
    }

    public List<Personagem> listarPersonagens() {
        return personagens;
    }

    public Personagem selecionarPersonagem(String nome) {
        this.personagemAtivo = personagens.stream()
                .filter(p -> p.getNome().equalsIgnoreCase(nome))
                .findFirst()
                .orElseThrow(() -> new PersonagemInexistenteException("Personagem não encontrado: " + nome));

        prepararNovoJogo();
        return this.personagemAtivo;
    }

    public void prepararNovoJogo() {
        if (personagemAtivo instanceof Guerreiro guerreiro) {
            guerreiro.setVida(100);
            guerreiro.setForca(15);
            guerreiro.setDano(25);
        } else if (personagemAtivo instanceof Mago mago) {
            mago.setVida(80);
            mago.setMagia(20);
            mago.setDano(30);
        }
        reiniciarInventario();
    }

    public void reiniciarInventario() {
        personagemAtivo.getInventario().clear();
        personagemAtivo.getInventario().add(new Item("Poção de Cura", "CURA", 20));
        personagemAtivo.getInventario().add(new Item("Poção de Cura", "CURA", 20));
    }

    public Item usarPocaoCura() {
        Item pocao = personagemAtivo.getInventario().stream()
                .filter(item -> "CURA".equalsIgnoreCase(item.getTipo()))
                .findFirst()
                .orElseThrow(() -> new ItemIndisponivelException("Você não possui mais poções de cura no inventário!"));

        personagemAtivo.getInventario().remove(pocao);
        recuperarVida(pocao.getCura());
        return pocao;
    }

    public void equiparArma(Item arma) {
        personagemAtivo.getInventario().add(arma);
        personagemAtivo.setDano(personagemAtivo.getDano() + arma.getBonusDano());
        if (personagemAtivo instanceof Guerreiro guerreiro) {
            guerreiro.setForca(guerreiro.getForca() + arma.getBonusDano());
        } else if (personagemAtivo instanceof Mago mago) {
            mago.setMagia(mago.getMagia() + arma.getBonusDano());
        }
    }

    public Personagem receberDano(int dano) {
        int novaVida = Math.max(0, personagemAtivo.getVida() - dano);
        personagemAtivo.setVida(novaVida);
        return personagemAtivo;
    }

    public Personagem recuperarVida(int quantidade) {
        int vidaMaxima = (personagemAtivo instanceof Mago) ? 80 : 100;
        int novaVida = Math.min(vidaMaxima, personagemAtivo.getVida() + quantidade);
        personagemAtivo.setVida(novaVida);
        return personagemAtivo;
    }

    public Personagem buscarPersonagem() {
        return personagemAtivo;
    }

    public int buscarAtaque() {
        return personagemAtivo.getDano();
    }
}