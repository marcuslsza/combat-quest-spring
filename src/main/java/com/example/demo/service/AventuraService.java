package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.exception.VidaInsuficienteException;

import java.util.Map;

@Service
public class AventuraService {

    @Autowired
    private PersonagemService personagemService;

    @Autowired
    private CenarioService cenarioService;

    private Aventura aventuraAtual;

    // 1. Monta a árvore e inicia no nó raiz
    public Aventura iniciarAventura() {
        Personagem heroi = personagemService.buscarPersonagem();
        heroi.setVida(100);
        personagemService.reiniciarInventario();

        Cenario raiz = montarArvoreCenarios();
        cenarioService.carregarArvore(raiz);

        Cenario primeiroCenario = cenarioService.iniciarCenarioAtual();
        Batalha batalha = criarBatalhaSeHouverInimigo(primeiroCenario, heroi);

        this.aventuraAtual = new Aventura(
                primeiroCenario,
                batalha,
                "Aventura iniciada em: " + primeiroCenario.getNome());
        return this.aventuraAtual;
    }

    // 2. Executa turno de combate (1 = Atacar, 2 = Curar)
    public Aventura jogarTurno(int opcao) {
        validarAventuraAtiva();

        Cenario cenario = cenarioService.getCenarioAtual();
        if (cenario.getEstado() != EstadoJogo.EM_COMBATE) {
            throw new IllegalStateException("Este cenário não está em combate. Use /escolher/{direcao} ou /avancar.");
        }

        Batalha batalha = aventuraAtual.getBatalhaAtual();
        Personagem heroi = batalha.getPersonagem();
        Inimigo inimigo = batalha.getInimigo();
        StringBuilder log = new StringBuilder();

        if (opcao == 1) {
            int dano = heroi.getDano();
            inimigo.setVida(Math.max(0, inimigo.getVida() - dano));
            log.append(heroi.atacar()).append(" ");
        } else if (opcao == 2) {
            Item pocao = personagemService.usarPocaoCura();
            log.append("Você usou ").append(pocao.getNome())
                    .append(" (+").append(pocao.getCura()).append(" HP)! ")
                    .append("Poções restantes: ").append(heroi.getInventario().size()).append(". ");
        } else {
            throw new IllegalArgumentException("Opção inválida! Use 1 para Atacar ou 2 para Curar.");
        }

        // Verifica vitória no nó atual
        if (inimigo.getVida() <= 0) {
            batalha.setEncerrada(true);
            cenarioService.finalizarCombate(true);
            personagemService.recuperarVida(100);

            log.append(inimigo.getNome())
                    .append(" derrotado! Sua vida foi restaurada ao máximo (100 HP). ");

            if ("Vampiro Nobre".equalsIgnoreCase(inimigo.getNome())) {
                Item espadaForte = new Item("Espada de Prata", "ARMA", 0, 5);
                personagemService.equiparArma(espadaForte);
                log.append("Você obteve a ")
                        .append(espadaForte.getNome())
                        .append(" (+5 de dano)! Dano atual: ")
                        .append(heroi.getDano())
                        .append(". ");
            }

            log.append("Chame POST /aventura/avancar para continuar.");
            batalha.setMensagemUltimoTurno(log.toString());
            aventuraAtual.setMensagem(log.toString());
            return aventuraAtual;
        }

        // Contra-ataque do inimigo
        int danoInimigo = inimigo.getDano();
        personagemService.receberDano(danoInimigo);
        log.append(inimigo.getNome()).append(" contra-atacou e causou ").append(danoInimigo).append(" de dano!");

        if (heroi.getVida() <= 0) {
            batalha.setEncerrada(true);
            cenarioService.finalizarCombate(false);
            aventuraAtual.setGameOver(true);
            log.append(" Você morreu! Chame POST /aventura/avancar para ver o desfecho.");
        }

        batalha.setMensagemUltimoTurno(log.toString());
        aventuraAtual.setMensagem(log.toString());
        return aventuraAtual;
    }

    // 3. Escolhe esquerda ou direita quando o nó for de decisão
    public Aventura escolherCaminho(String direcao) {
        validarAventuraAtiva();

        Map<String, Object> resultado = cenarioService.escolherCaminho(direcao);
        String msg = resultado.get("mensagem") + " Chame POST /aventura/avancar para seguir.";
        aventuraAtual.setMensagem(msg);
        return aventuraAtual;
    }

    // 4. Move para o próximo nó da árvore (esquerda ou direita conforme o estado)
    public Aventura avancarCenario() {
        if (aventuraAtual == null) {
            throw new IllegalStateException("Inicie a aventura primeiro em POST /aventura/iniciar.");
        }

        Map<String, Object> resultado = cenarioService.avancarParaProximoCenario();
        Cenario proximo = (Cenario) resultado.get("cenarioAtual");
        aventuraAtual.setCenarioAtual(proximo);

        // Se chegou em um nó folha, encerra a aventura sem chamar iniciarCenarioAtual()
        if (proximo.isFolha()) {
            aventuraAtual.setBatalhaAtual(null);
            if (proximo.isVitoria()) {
                aventuraAtual.setAventuraConcluida(true);
            } else {
                aventuraAtual.setGameOver(true);
            }
            aventuraAtual.setMensagem((String) resultado.get("aviso"));
            return aventuraAtual;
        }

        cenarioService.iniciarCenarioAtual();
        Personagem heroi = personagemService.buscarPersonagem();
        Batalha novaBatalha = criarBatalhaSeHouverInimigo(proximo, heroi);

        aventuraAtual.setBatalhaAtual(novaBatalha);
        aventuraAtual.setMensagem("Você entrou em: " + proximo.getNome() + " — " + proximo.getDescricao());
        return aventuraAtual;
    }

    public Aventura verAventura() {
        return aventuraAtual;
    }

    private Batalha criarBatalhaSeHouverInimigo(Cenario cenario, Personagem heroi) {
        if (cenario.getInimigo() != null) {
            return new Batalha(heroi, cenario.getInimigo());
        }
        return null;
    }

    private void validarAventuraAtiva() {
        if (aventuraAtual == null) {
            throw new IllegalStateException("Inicie a aventura primeiro.");
        }
        Personagem heroi = personagemService.buscarPersonagem();
        if (heroi.getVida() <= 0) {
            throw new VidaInsuficienteException("Seu personagem está sem vida e não pode realizar ações!");
        }
        if (aventuraAtual.isGameOver() || aventuraAtual.isAventuraConcluida()) {
            throw new IllegalStateException("A aventura já foi encerrada.");
        }
    }

    // Montagem da árvore binária (6 nós: combates, decisão e finais)
    private Cenario montarArvoreCenarios() {
        // Nós folha (Finais)
        Cenario fimVitoria = new Cenario(
                "Salão Libertado",
                "Você derrotou o Conde Drácula e salvou o reino!",
                null, null, null);
        fimVitoria.setVitoria(true);

        Cenario fimDerrota = new Cenario(
                "Abismo das Sombras",
                "Suas forças se esgotaram e as trevas venceram.",
                null, null, null);

        // Nível 2: Chefe final
        Cenario tronoSombras = new Cenario(
                "Trono das Sombras",
                "O Conde Drácula aguarda no altar.",
                new Inimigo("Conde Drácula", 120, 20),
                fimVitoria,
                fimDerrota);

        // Nível 2: Combate intermediário
        Cenario criptaEsquecida = new Cenario(
                "Cripta Esquecida",
                "Um Vampiro Nobre guarda a passagem para o trono.",
                new Inimigo("Vampiro Nobre", 80, 15),
                tronoSombras,
                fimDerrota);

        // Nível 1: Nó de decisão (sem inimigo)
        Cenario encruzilhada = new Cenario(
                "Encruzilhada da Névoa",
                "Escolha 'esquerda' para passar pela Cripta Esquecida ou 'direita' para ir direto ao Trono das Sombras.",
                null,
                criptaEsquecida,
                tronoSombras);

        // Nível 0: Raiz
        return new Cenario(
                "Floresta dos Goblins",
                "Um Goblin Batedor bloqueia a entrada da floresta.",
                new Inimigo("Goblin Batedor", 50, 10),
                encruzilhada,
                fimDerrota);
    }
}