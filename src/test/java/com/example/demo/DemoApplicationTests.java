package com.example.demo;

import com.example.demo.exception.ItemIndisponivelException;
import com.example.demo.exception.PersonagemInexistenteException;
import com.example.demo.exception.VidaInsuficienteException;
import com.example.demo.model.Aventura;
import com.example.demo.model.EstadoJogo;
import com.example.demo.model.Personagem;
import com.example.demo.service.AventuraService;
import com.example.demo.service.PersonagemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DemoApplicationTests {

	@Autowired
	private AventuraService aventuraService;

	@Autowired
	private PersonagemService personagemService;

	@BeforeEach
	void prepararAmbiente() {
		// Garante que cada teste comece limpo com o Guerreiro Link e a árvore
		// reiniciada
		personagemService.selecionarPersonagem("Link");
		aventuraService.iniciarAventura();
	}

	@Test
	void testAtaqueEPolimorfismo() {
		// Verifica ataque do Guerreiro (25 de dano) contra Goblin Batedor (50 HP)
		Aventura aventura = aventuraService.jogarTurno(1);
		assertEquals(25, aventura.getBatalhaAtual().getInimigo().getVida());
		assertEquals(90, aventura.getBatalhaAtual().getPersonagem().getVida());
		assertTrue(aventura.getBatalhaAtual().getMensagemUltimoTurno().contains("espada mestra"));

		// Verifica troca para o Mago Merlin (30 de dano) e polimorfismo no método
		// atacar()
		Personagem mago = personagemService.selecionarPersonagem("Merlin");
		assertEquals(30, mago.getDano());
		assertTrue(mago.atacar().contains("chama ardente"));
	}

	@Test
	void testCuraComPocaoEItemIndisponivelException() {
		// Recebe 10 de dano do Goblin no primeiro turno (Link fica com 90 HP)
		aventuraService.jogarTurno(1);

		// Usa a 1ª poção (+20 HP, limitado ao máximo de 100) e sofre 10 de
		// contra-ataque -> 90 HP
		Aventura aposPrimeiraPocao = aventuraService.jogarTurno(2);
		assertEquals(90, aposPrimeiraPocao.getBatalhaAtual().getPersonagem().getVida());
		assertEquals(1, aposPrimeiraPocao.getBatalhaAtual().getPersonagem().getInventario().size());

		// Usa a 2ª poção e zera o inventário
		Aventura aposSegundaPocao = aventuraService.jogarTurno(2);
		assertEquals(0, aposSegundaPocao.getBatalhaAtual().getPersonagem().getInventario().size());

		// Tentar usar uma 3ª poção sem ter no inventário deve lançar
		// ItemIndisponivelException
		assertThrows(ItemIndisponivelException.class, () -> aventuraService.jogarTurno(2));
	}

	@Test
	void testCuraPosBatalhaECaminhoEsquerdaComEspada() {
		// Derrota o Goblin Batedor (2 golpes de 25 de dano)
		aventuraService.jogarTurno(1);
		Aventura posGoblin = aventuraService.jogarTurno(1);

		// Confirma restauração total da vida (100 HP) ao vencer o combate
		assertEquals(100, posGoblin.getBatalhaAtual().getPersonagem().getVida());

		// Avança para a Encruzilhada da Névoa e escolhe o caminho da esquerda (Cripta
		// Esquecida)
		aventuraService.avancarCenario();
		aventuraService.escolherCaminho("esquerda");
		Aventura cripta = aventuraService.avancarCenario();
		assertEquals("Cripta Esquecida", cripta.getCenarioAtual().getNome());

		// Derrota o Vampiro Nobre (80 HP -> 4 golpes de 25 de dano)
		aventuraService.jogarTurno(1);
		aventuraService.jogarTurno(1);
		aventuraService.jogarTurno(1);
		Aventura posVampiro = aventuraService.jogarTurno(1);

		// Confirma recompensa da Espada de Prata (+5 de dano -> total 30) e vida cheia
		assertEquals(30, posVampiro.getBatalhaAtual().getPersonagem().getDano());
		assertEquals(100, posVampiro.getBatalhaAtual().getPersonagem().getVida());
		assertTrue(posVampiro.getBatalhaAtual().getPersonagem().getInventario().stream()
				.anyMatch(item -> "Espada de Prata".equals(item.getNome())));
	}

	@Test
	void testNavegacaoArvoreBinariaAteVitoriaFinal() {
		// 1. Raiz: vence o Goblin Batedor
		aventuraService.jogarTurno(1);
		aventuraService.jogarTurno(1);

		// 2. Nível 1: Encruzilhada da Névoa -> escolhe atalho da direita para o chefe
		Aventura encruzilhada = aventuraService.avancarCenario();
		assertEquals(EstadoJogo.EM_DECISAO, encruzilhada.getCenarioAtual().getEstado());
		aventuraService.escolherCaminho("direita");

		// 3. Nível 2: Trono das Sombras -> enfrenta Conde Drácula (120 HP, 20 Dano)
		Aventura trono = aventuraService.avancarCenario();
		assertEquals("Trono das Sombras", trono.getCenarioAtual().getNome());

		// 5 golpes de 25 de dano derrotam Drácula antes do 5º contra-ataque (Link
		// sobrevive com 20 HP)
		for (int i = 0; i < 5; i++) {
			aventuraService.jogarTurno(1);
		}

		// 4. Nó Folha: avança para o desfecho de vitória
		Aventura desfecho = aventuraService.avancarCenario();
		assertTrue(desfecho.getCenarioAtual().isFolha());
		assertTrue(desfecho.getCenarioAtual().isVitoria());
		assertTrue(desfecho.isAventuraConcluida());
		assertEquals("Salão Libertado", desfecho.getCenarioAtual().getNome());
	}

	@Test
	void testExcecoesDePersonagemVidaEFluxo() {
		// Personagem inexistente na lista filtrada por Stream
		assertThrows(PersonagemInexistenteException.class,
				() -> personagemService.selecionarPersonagem("Ganondorf"));

		// Tentar avançar na árvore sem finalizar o combate atual
		assertThrows(IllegalStateException.class,
				() -> aventuraService.avancarCenario());

		// Tentar agir com 0 pontos de vida
		personagemService.receberDano(100);
		assertThrows(VidaInsuficienteException.class,
				() -> aventuraService.jogarTurno(1));
	}
}