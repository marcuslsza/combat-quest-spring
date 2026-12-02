package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AventuraService {

    @Autowired
    private PersonagemService personagemService;

    private Aventura aventuraAtual;

    // 1. Inicia no cenário escolhido pelo jogador (1, 2 ou 3)
    public Aventura iniciarAventura(int cenarioInicial) {
        Personagem heroi = personagemService.buscarPersonagem();
        heroi.setVida(100);

        this.aventuraAtual = montarCenario(cenarioInicial, heroi);
        return this.aventuraAtual;
    }

    // 2. Executa o turno
    public Aventura jogarTurno(int opcao) {
        if (aventuraAtual == null || aventuraAtual.isGameOver() || aventuraAtual.isAventuraConcluida()) {
            return aventuraAtual;
        }

        Batalha batalha = aventuraAtual.getBatalhaAtual();

        if (batalha.isEncerrada()) {
            batalha.setMensagemUltimoTurno(
                    "Inimigo derrotado! Escolha o próximo cenário via /aventura/ir-para/{numero}.");
            return aventuraAtual;
        }

        Personagem heroi = batalha.getPersonagem();
        Inimigo inimigo = batalha.getInimigo();
        StringBuilder log = new StringBuilder();

        if (opcao == 1) {
            int dano = 25;
            inimigo.setVida(Math.max(0, inimigo.getVida() - dano));
            if (heroi instanceof Atacar atacante) {
                log.append(atacante.atacar()).append(" Causou ").append(dano).append(" de dano! ");
            } else {
                log.append("Você causou ").append(dano).append(" de dano! ");
            }
        } else if (opcao == 2) {
            personagemService.recuperarVida(20);
            log.append("Você bebeu uma poção (+20 HP)! ");
        }

        // Checa vitória na batalha atual
        if (inimigo.getVida() <= 0) {
            batalha.setEncerrada(true);

            // Registra que este cenário específico foi vencido
            aventuraAtual.getCenariosConcluidos().add(aventuraAtual.getCenarioAtual());

            // Só zera o jogo quando os 3 cenários estiverem na lista de concluídos
            if (aventuraAtual.getCenariosConcluidos().size() == 3) {
                aventuraAtual.setAventuraConcluida(true);
                log.append(inimigo.getNome()).append(" caiu! Você completou TODOS os 3 cenários!");
            } else {
                log.append(inimigo.getNome()).append(" derrotado! Cenários concluídos: ")
                        .append(aventuraAtual.getCenariosConcluidos())
                        .append(". Escolha o próximo em /aventura/ir-para/{1, 2 ou 3}.");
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

    // 3. Viaja para qualquer cenário escolhido pelo jogador
    public Aventura irParaCenario(int destino) {
        if (aventuraAtual == null) {
            throw new RuntimeException("Inicie a aventura primeiro.");
        }
        if (!aventuraAtual.getBatalhaAtual().isEncerrada()) {
            aventuraAtual.getBatalhaAtual()
                    .setMensagemUltimoTurno("Você não pode sair no meio da batalha! Derrote o inimigo atual primeiro.");
            return aventuraAtual;
        }
        if (aventuraAtual.getCenariosConcluidos().contains(destino)) {
            aventuraAtual.getBatalhaAtual()
                    .setMensagemUltimoTurno("Você já limpou o cenário " + destino + "! Escolha outro.");
            return aventuraAtual;
        }
        if (aventuraAtual.isGameOver() || aventuraAtual.isAventuraConcluida()) {
            return aventuraAtual;
        }

        // Salva o histórico de cenários já vencidos antes de trocar de tela
        Set<Integer> historico = aventuraAtual.getCenariosConcluidos();
        Personagem heroi = aventuraAtual.getBatalhaAtual().getPersonagem();

        this.aventuraAtual = montarCenario(destino, heroi);
        this.aventuraAtual.setCenariosConcluidos(historico); // Restaura o histórico na nova tela

        return this.aventuraAtual;
    }

    private Aventura montarCenario(int numero, Personagem heroi) {
        return switch (numero) {
            case 1 -> new Aventura(1, "1. Floresta dos Goblins",
                    new Batalha(heroi, new Inimigo("Goblin Batedor", 50, 10)));
            case 2 -> new Aventura(2, "2. Cripta Esquecida",
                    new Batalha(heroi, new Inimigo("Vampiro Nobre", 80, 15)));
            case 3 -> new Aventura(3, "3. Trono das Sombras (Chefe)",
                    new Batalha(heroi, new Inimigo("Conde Drácula", 120, 20)));
            default -> throw new IllegalArgumentException("Cenário inválido! Escolha 1, 2 ou 3.");
        };
    }
}