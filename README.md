# Combat Quest Spring — Aventura Solo (RPG)
API REST desenvolvida em Java com Spring Boot para a disciplina de Linguagem de Programação II (Java), evoluindo o jogo Aventura Solo com conceitos de Orientação a Objetos, Collections, Streams e Lambdas, Tratamento de Exceções, Testes Unitários e Árvores Binárias de Decisão.
**Repositório no GitHub:** [Combat Quest Spring](https://github.com/marcuslsza/combat-quest-spring)

---

## Integrantes do Grupo
### Julia de Medeiros Borba
### Annita Aquino Freitas
### Matheus Lucheze Lopes
### Marcus Vinicius de Lima Souza

---

## Proposta e História do Jogo
O jogador pode escolher entre o guerreiro **Link** (`100 HP` / `25 Dano`) e o mago **Merlin** (`80 HP` / `30 Dano`) em uma jornada para derrotar o Conde Drácula e libertar o reino das trevas. A progressão da partida é estruturada em uma árvore binária de cenários, onde cada nó representa um desafio de combate ou uma encruzilhada de decisão:
- Floresta dos Goblins (Raiz): Combate inicial contra o Goblin Batedor (`50 HP` / `10 Dano`).
- Encruzilhada da Névoa (Nó de Decisão): O jogador escolhe seguir pela esquerda ou pela direita:
- Caminho da Esquerda — Cripta Esquecida: Enfrenta o Vampiro Nobre (`80 HP` / `15 Dano`). Ao vencê-lo, recebe a Espada de Prata (`+5` de dano permanente) antes de seguir para o chefe final.
- Caminho da Direita — Atalho Direto: Segue diretamente para o confronto contra o chefe final sem o bônus da espada.
- Trono das Sombras (Chefe Final): Batalha decisiva contra o Conde Drácula (`120 HP` / `20 Dano`).
- Finais (Nós Folha):
- Salão Libertado: Vitória ao derrotar o Conde Drácula.
- Abismo das Sombras: Derrota caso os pontos de vida do personagem cheguem a zero.

---

## Conceitos Aplicados
- Encapsulamento, Herança, Polimorfismo e Interfaces: `Guerreiro` e `Mago` herdam da classe abstrata `Personagem` e implementam a interface `Atacar`, sobrescrevendo o método `atacar()` com comportamentos e danos específicos.
- Árvore Binária de Decisões: Implementada através da classe `Cenario` como nó (`esquerda` e `direita`) e controlada pela máquina de estados `EstadoJogo` (`NAO_INICIADO`, `EM_DECISAO`, `EM_COMBATE`, `VITORIA`, `DERROTA`) no `CenarioService`.
- Collections, Streams e Lambdas: Tanto a lista de personagens disponíveis (`Guerreiro` e `Mago`) quanto o inventário de `Item` utilizam `List`. O projeto aplica `.stream().filter(...)` com expressões lambda para selecionar o personagem ativo pelo nome e para localizar e consumir poções de cura.
- Tratamento de Exceções: Exceções customizadas tratadas globalmente via `@RestControllerAdvice` (`GlobalExceptionHandler`), retornando respostas HTTP padronizadas em JSON:
  - `PersonagemInexistenteException` (`404 Not Found`): lançada ao tentar selecionar um nome de personagem que não existe na lista.
  - `VidaInsuficienteException` (`400 Bad Request`): lançada se o personagem tentar executar uma ação com `0 HP`.
  - `ItemIndisponivelException` (`400 Bad Request`): lançada ao tentar usar uma poção quando o inventário não possui mais unidades.
- API REST e Maven: Projeto gerenciado via Maven (`pom.xml`) expondo endpoints RESTful sem necessidade de banco de dados (armazenamento em memória).

---

## Pré-requisitos
- Java JDK 17 ou superior (testado com Java 21/25)
- Maven (ou o Maven Wrapper `./mvnw` / `mvnw.cmd` já incluso no projeto)
- Cliente HTTP para testar os endpoints (Postman, Insomnia ou Thunder Client)

---

## Como Executar o Projeto
1. Clonar ou extrair o projeto
Abra o terminal na pasta raiz do projeto (`combat-quest-spring`), onde está localizado o arquivo `pom.xml`.
2. Compilar e rodar a aplicação

### No Windows (PowerShell ou CMD):
```bash
.\mvnw.cmd spring-boot:run
```

### No Linux / macOS:
```bash
./mvnw spring-boot:run
```

(Alternativamente, execute a classe `DemoApplication.java` diretamente pela sua IDE — VS Code, IntelliJ ou Eclipse).

3. Verificar se o servidor subiu
Quando o console exibir `Tomcat started on port 8080`, acesse no navegador ou no Postman:
```text
GET http://localhost:8080/
```

Resposta esperada:
```text
!Bem vindo à aventura RPG solo!
```

---

## Como Executar os Testes
Para rodar os testes unitários configurados com JUnit 5:
```bash
.\mvnw.cmd test
```
(No Linux/macOS, utilize `./mvnw test`.)

---

## Endpoints da API REST e Guia de Testes (Postman)
### 1. Fluxo Principal da Aventura (Árvore Binária)
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST`	| `/aventura/iniciar`	| Inicia uma nova partida no nó raiz (Floresta dos Goblins), restaura a vida para `100` e entrega `2` Poções de Cura (`+20 HP` cada).| 
| `GET`	| `/aventura`	| Consulta o estado atual da aventura, o cenário, o inventário e a batalha em andamento.| 
| `POST`	| `/aventura/acao/1`	| Atacar: Desfere um golpe no inimigo atual e recebe o contra-ataque. Ao vencer, a vida do herói é restaurada ao máximo (`100 HP`).| 
| `POST`	| `/aventura/acao/2`	| Usar Poção: Consome uma Poção de Cura do inventário (`+20 HP`). Lança `ItemIndisponivelException` (`400 Bad Request`) se acabarem as poções.| 
| `POST`	| `/aventura/escolher/esquerda`	| Escolhe o caminho da esquerda quando o cenário estiver em `EM_DECISAO`.| 
| `POST`	| `/aventura/escolher/direita`	| Escolhe o caminho da direita quando o cenário estiver em `EM_DECISAO`.| 
| `POST`	| `/aventura/avancar`	| Avança o ponteiro da árvore binária para o próximo nó (`esquerda` em caso de vitória; `direita` em caso de derrota).| 
### 2. Consulta e Manipulação do Personagem
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/personagem` | Retorna os atributos atuais do herói selecionado (nome, vida, dano, força/magia e inventário). |
| `GET` | `/personagem/todos` | Lista todos os personagens disponíveis para jogar (`Link` e `Merlin`). |
| `POST` | `/personagem/selecionar/{nome}` | Seleciona o personagem ativo pelo nome usando `Stream` (ou retorna `404` com `PersonagemInexistenteException`). |
| `POST` | `/personagem/dano/{dano}` | Aplica uma quantidade específica de dano ao personagem ativo. |
| `POST` | `/personagem/recuperar/{quantidade}` | Recupera pontos de vida do personagem (limitado ao máximo de `100 HP` para Guerreiro e `80 HP` para Mago). |
### 3. Batalha Rápida (Modo Avulso)
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST`	| `/batalha/iniciar`	| Inicia um combate avulso contra o Drácula.| 
| `POST`	| `/batalha/acao/{opcao}`	| Executa um turno (`1` = Atacar, `2` = Recuperar Vida).| 
| `GET`	| `/batalha`	| Consulta o status da batalha avulsa.| 

---

## Roteiro Rápido para Demonstração
- Consulte os heróis disponíveis em `GET http://localhost:8080/personagem/todos` e, se quiser jogar com o Mago, envie `POST http://localhost:8080/personagem/selecionar/Merlin`.
- Inicie o jogo com `POST http://localhost:8080/aventura/iniciar`.
- Derrote o Goblin Batedor enviando `POST http://localhost:8080/aventura/acao/1`.
- Avance para a encruzilhada com `POST http://localhost:8080/aventura/avancar`.
- Escolha o caminho da espada enviando `POST http://localhost:8080/aventura/escolher/esquerda` e depois `POST http://localhost:8080/aventura/avancar`.
- Derrote o Vampiro Nobre usando `POST http://localhost:8080/aventura/acao/1` (e `/acao/2` se precisar curar) para ganhar a Espada de Prata (`+5` de dano).
- Avance para o chefe final com `POST http://localhost:8080/aventura/avancar`, derrote o Conde Drácula e envie `POST http://localhost:8080/aventura/avancar` uma última vez para alcançar o **Salão Libertado (Vitória)**!