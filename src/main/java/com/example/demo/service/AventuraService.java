package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AventuraService {

    @Autowired
    private PersonagemService personagemService;

    private Aventura aventuraAtual;

    // 1. Começa do zero no Cenário 1
    public Aventura iniciarAventura() {
        Personagem heroi = personagemService.buscarPersonagem();
        heroi.setVida(100); // Garante vida cheia no início da campanha

        this.aventuraAtual = montarCenario(1, heroi);
        return this.aventuraAtual;
    }

    // 2. Executa o turno dentro da batalha do cenário atual
    public Aventura jogarTurno(int opcao) {
        if (aventuraAtual == null || aventuraAtual.isGameOver() || aventuraAtual.isAventuraConcluida()) {
            return aventuraAtual;
        }

        Batalha batalha = aventuraAtual.getBatalhaAtual();

        // Se a luta atual já acabou, avisa para avançar de cenário
        if (batalha.isEncerrada()) {
            batalha.setMensagemUltimoTurno("Inimigo já derrotado! Chame /aventura/avancar para ir ao próximo cenário.");
            return aventuraAtual;
        }

        Personagem heroi = batalha.getPersonagem();
        Inimigo inimigo = batalha.getInimigo();
        StringBuilder log = new StringBuilder();

        // Ação do Jogador
        if (opcao == 1) {
            int dano = 25;
            inimigo.setVida(Math.max(0, inimigo.getVida() - dano));
            log.append("Você causou ").append(dano).append(" de dano! ");
        } else if (opcao == 2) {
            personagemService.recuperarVida(20);
            log.append("Você bebeu uma poção (+20 HP)! ");
        }

        // Checa vitória na batalha atual
        if (inimigo.getVida() <= 0) {
            batalha.setEncerrada(true);

            if (aventuraAtual.getCenarioAtual() == 3) {
                aventuraAtual.setAventuraConcluida(true);
                log.append(inimigo.getNome()).append(" caiu! Parabéns, você zerou os 3 cenários!");
            } else {
                log.append(inimigo.getNome()).append(" derrotado! Use /aventura/avancar para o cenário ")
                        .append(aventuraAtual.getCenarioAtual() + 1).append(".");
            }

            batalha.setMensagemUltimoTurno(log.toString());
            return aventuraAtual;
        }

        // Contra-ataque do Inimigo
        int danoInimigo = inimigo.getDano();
        personagemService.receberDano(danoInimigo);
        log.append(inimigo.getNome()).append(" atacou e causou ").append(danoInimigo).append(" de dano!");

        if (heroi.getVida() <= 0) {
            batalha.setEncerrada(true);
            aventuraAtual.setGameOver(true);
            log.append(" Você morreu! Fim de aventura.");
        }

        batalha.setMensagemUltimoTurno(log.toString());
        return aventuraAtual;
    }

    // 3. Lógica de transição entre cenários
    public Aventura avancarCenario() {
        if (aventuraAtual == null) {
            throw new RuntimeException("Inicie a aventura primeiro.");
        }
        if (!aventuraAtual.getBatalhaAtual().isEncerrada()) {
            aventuraAtual.getBatalhaAtual()
                    .setMensagemUltimoTurno("Você não pode fugir! Derrote o inimigo atual primeiro.");
            return aventuraAtual;
        }
        if (aventuraAtual.isGameOver() || aventuraAtual.isAventuraConcluida()) {
            return aventuraAtual;
        }

        int proximoNumero = aventuraAtual.getCenarioAtual() + 1;
        Personagem heroi = aventuraAtual.getBatalhaAtual().getPersonagem(); // Mantém o mesmo herói e sua vida atual

        this.aventuraAtual = montarCenario(proximoNumero, heroi);
        return this.aventuraAtual;
    }

    // Fábrica que cria o cenário e o inimigo correspondente
    private Aventura montarCenario(int numero, Personagem heroi) {
        return switch (numero) {
            case 1 -> new Aventura(1, "1. Floresta dos Goblins",
                    new Batalha(heroi, new Inimigo("Goblin Batedor", 50, 10)));
            case 2 -> new Aventura(2, "2. Cripta Esquecida",
                    new Batalha(heroi, new Inimigo("Vampiro Nobre", 80, 15)));
            case 3 -> new Aventura(3, "3. Trono das Sombras (Chefe)",
                    new Batalha(heroi, new Inimigo("Conde Drácula", 120, 20)));
            default -> throw new IllegalArgumentException("Cenário inválido");
        };
    }
}