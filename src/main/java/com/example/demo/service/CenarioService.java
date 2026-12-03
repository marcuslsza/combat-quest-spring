package com.example.demo.service;

import com.example.demo.model.Cenario;
import com.example.demo.model.EstadoJogo;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CenarioService {

    private Cenario raiz;
    private Cenario cenarioAtual;

    public void carregarArvore(Cenario raiz) {
        if (raiz == null) {
            throw new IllegalArgumentException("O cenário raiz não pode ser nulo.");
        }
        this.raiz = raiz;
        this.cenarioAtual = raiz;
    }

    // 1. Sai de NAO_INICIADO para EM_DECISAO ou EM_COMBATE
    public Cenario iniciarCenarioAtual() {
        validarCenarioCarregado();

        if (cenarioAtual.isFolha()) {
            throw new IllegalStateException("Este é um cenário final. O jogo acabou.");
        }

        if (cenarioAtual.getInimigo() != null) {
            cenarioAtual.entra_combate();
        } else {
            cenarioAtual.entra_decisao();
        }
        return cenarioAtual;
    }

    // 2A. Ação quando está EM_DECISAO
    public Map<String, Object> escolherCaminho(String direcao) {
        validarCenarioCarregado();

        if ("esquerda".equalsIgnoreCase(direcao)) {
            cenarioAtual.escolhe_esquerda(); // Muda estado para VITORIA
            return Map.of(
                    "mensagem", "Você escolheu seguir pelo caminho da esquerda.",
                    "cenario", cenarioAtual);
        } else if ("direita".equalsIgnoreCase(direcao)) {
            cenarioAtual.escolhe_direita(); // Muda estado para DERROTA
            return Map.of(
                    "mensagem", "Você escolheu seguir pelo caminho da direita.",
                    "cenario", cenarioAtual);
        } else {
            throw new IllegalArgumentException("Direção inválida. Use 'esquerda' ou 'direita'.");
        }
    }

    // 2B. Finalização quando está EM_COMBATE (chamado quando vida do inimigo ou
    // jogador zera)
    public Map<String, Object> finalizarCombate(boolean jogadorVenceu) {
        validarCenarioCarregado();

        if (jogadorVenceu) {
            cenarioAtual.agora_venceu();
            return Map.of(
                    "mensagem", "Você venceu o combate contra " + cenarioAtual.getInimigo().getNome() + "!",
                    "cenario", cenarioAtual);
        } else {
            cenarioAtual.agora_perdeu();
            return Map.of(
                    "mensagem", "Você foi derrotado por " + cenarioAtual.getInimigo().getNome() + ".",
                    "cenario", cenarioAtual);
        }
    }

    // 3. Sai de VITORIA/DERROTA e move o ponteiro para o próximo nó da árvore
    public Map<String, Object> avancarParaProximoCenario() {
        validarCenarioCarregado();

        boolean veioDeVitoria = (cenarioAtual.getEstado() == EstadoJogo.VITORIA);

        if (veioDeVitoria) {
            cenarioAtual = cenarioAtual.getEsquerda();
        } else if (cenarioAtual.getEstado() == EstadoJogo.DERROTA) {
            cenarioAtual = cenarioAtual.getDireita();
        } else {
            throw new IllegalStateException("Finalize a decisão ou o combate antes de avançar.");
        }

        if (cenarioAtual == null) {
            throw new IllegalStateException("Não há próximo cenário configurado nesta direção.");
        }

        if (cenarioAtual.isFolha() && veioDeVitoria) {
            cenarioAtual.setVitoria(true);
            cenarioAtual.setEstado(EstadoJogo.VITORIA);
        }

        String statusFinal = cenarioAtual.isFolha()
                ? (cenarioAtual.isVitoria() ? "FIM DE JOGO - VITÓRIA!" : "FIM DE JOGO - DERROTA!")
                : "Novo cenário alcançado. Inicie o cenário para agir.";

        return Map.of(
                "aviso", statusFinal,
                "cenarioAtual", cenarioAtual);
    }

    public Cenario getCenarioAtual() {
        validarCenarioCarregado();
        return cenarioAtual;
    }

    private void validarCenarioCarregado() {
        if (cenarioAtual == null) {
            throw new IllegalStateException("Nenhum cenário está carregado na memória.");
        }
    }
}