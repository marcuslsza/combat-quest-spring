package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BatalhaService {

    @Autowired
    private PersonagemService personagemService; // Usa o seu service já existente

    private Batalha batalhaAtual;

    // 1. Inicia a luta (substitui o início do main)
    public Batalha iniciarBatalha() {
        Personagem heroi = personagemService.buscarPersonagem();
        Inimigo inimigo = new Inimigo("Drácula", 100, 15); // Ou busca do InimigoService

        this.batalhaAtual = new Batalha(heroi, inimigo);
        return batalhaAtual;
    }

    // 2. Executa um turno baseado na escolha do jogador (1 = Atacar, 2 = Poção)
    public Batalha executarAcao(int opcao) {
        if (batalhaAtual == null) {
            throw new RuntimeException("Nenhuma batalha iniciada! Chame /batalha/iniciar primeiro.");
        }
        if (batalhaAtual.isEncerrada()) {
            batalhaAtual.setMensagemUltimoTurno("A batalha já acabou! Inicie uma nova.");
            return batalhaAtual;
        }

        Personagem heroi = batalhaAtual.getPersonagem();
        Inimigo inimigo = batalhaAtual.getInimigo();
        StringBuilder log = new StringBuilder();

        // --- TURNO DO JOGADOR (O antigo switch/case do Scanner) ---
        if (opcao == 1) {
            int danoHeroi = 20; // Pode pegar de heroi.getAtaque()
            inimigo.setVida(Math.max(0, inimigo.getVida() - danoHeroi));
            log.append(heroi.atacar());
        } else if (opcao == 2) {
            personagemService.recuperarVida(25);
            log.append("Você bebeu uma poção e recuperou 25 de vida! ");
        } else {
            batalhaAtual.setMensagemUltimoTurno("Opção inválida! Use 1 para Atacar ou 2 para Poção.");
            return batalhaAtual;
        }

        // Verifica se o inimigo morreu antes de contra-atacar
        if (inimigo.getVida() <= 0) {
            batalhaAtual.setEncerrada(true);
            personagemService.recuperarVida(100);
            log.append(inimigo.getNome()).append(" foi derrotado! Você venceu e recuperou toda a vida!");
            batalhaAtual.setMensagemUltimoTurno(log.toString());
            return batalhaAtual;
        }

        // --- TURNO DO INIMIGO (Contra-ataque automático) ---
        int danoInimigo = inimigo.getDano(); // Polimorfismo funcionando aqui!
        personagemService.receberDano(danoInimigo); // Reaproveitando seu método!
        log.append(inimigo.getNome()).append(" contra-atacou e causou ").append(danoInimigo).append(" de dano!");

        // Verifica se o personagem morreu
        if (heroi.getVida() <= 0) {
            batalhaAtual.setEncerrada(true);
            log.append(" Você morreu! Game Over.");
        }

        batalhaAtual.setMensagemUltimoTurno(log.toString());
        return batalhaAtual;
    }

    public Batalha verStatus() {
        return batalhaAtual;
    }
}