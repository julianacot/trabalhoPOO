#  Labirinto de Mistérios — Projeto de Auditoria, Testes e Qualidade de Software

Este repositório contém o projeto **Labirinto de Mistérios**, utilizado como objeto de estudo na disciplina de **Testes e Qualidade de Software** para aplicação prática de técnicas de Garantia da Qualidade (QA), testes automatizados (unitários e de integração), análise de regressão via histórico Git e documentação técnica baseada na norma **ISO/IEC/IEEE 29119-3:2021**.

---

##  Identificação do Projeto e Controle de Versão

* **Software Testado:** Labirinto de Mistérios (Jogo 2D em Java Swing)
* **Repositório Original:** [Gerso7/trabalhoPOO](https://github.com/Gerso7/trabalhoPOO)
* **Branch Principal:** `main`
* **Branch de Trabalho (QA):** `testes-qualidade`
* **Commit de Referência Original:** `b98a503` (*Update Labirinto.java*)
* **Commit de Configuração do Ambiente de Testes:** `5aa1a60` (*Configura ambiente de testes com JUnit 5*)

---

##  Sobre o Software

O **Labirinto de Mistérios** é um jogo desenvolvido em Java utilizando a biblioteca gráfica **Swing**, onde o jogador controla um aventureiro em um tabuleiro $10 \times 10$ gerado aleatoriamente, buscando coletar tesouros, evitar armadilhas e destruir paredes estrategicamente.

### Funcionalidades Principais
* **Movimentação:** Deslocamento pelo labirinto usando as teclas `W`, `A`, `S`, `D` ou setas direcionais.
* **Coleta de Tesouros:** Itens distribuídos pelo mapa que concedem pontos e avançam o nível quando todos são coletados.
* **Sistema de Poderes:** Habilidade especial (tecla `P`) para destruir paredes adjacentes (limitada a 2 usos por partida).
* **Perigos:** Armadilhas ocultas que encerram a partida (`Game Over`) ao serem tocadas.
* **Customização:** Seleção de skins para o personagem no menu inicial (`kevin_hart_gato`, `rudiger`, `sociologo`, `batman`).
* **Ranking:** Registro em memória da pontuação dos jogadores ao término de cada partida.

### Controles do Jogo
| Tecla | Ação |
| :--- | :--- |
| `W` / `↑` | Mover para cima |
| `S` / `↓` | Mover para baixo |
| `A` / `←` | Mover para a esquerda |
| `D` / `→` | Mover para a direita |
| `P` | Usar poder especial (destruir parede adjacente) |

---

##  Ambiente e Configuração de Execução

* **Sistema Operacional:** Windows 11
* **Linguagem / JDK:** Java (Eclipse Temurin 21)
* **Framework de Testes:** JUnit 5 (`junit-platform-console-standalone-1.14.3.jar` armazenado em `lib/`, com integridade validada via SHA-256)
* **Editor / Ferramentas:** Visual Studio Code e Git

### Ajuste de Portabilidade Realizado
Durante a preparação do ambiente, identificou-se que o código original (`Labirinto.java`) utilizava caminhos absolutos locais para carregar as imagens das skins. Os caminhos foram ajustados para referências relativas na raiz do projeto, viabilizando a compilação e execução sem alterar as regras de negócio.

### Como Compilar e Executar o Jogo
```bash
# Compilar o jogo
javac Labirinto.java

# Executar o jogo
java Labirinto
```

---

##  Estratégia e Suíte de Testes (JUnit 5)

### Como Executar os Testes Automatizados
A partir da raiz do projeto, utilize o console standalone do JUnit 5 para compilar e executar as classes de teste:

```bash
# Compilar os testes
javac -cp "lib/junit-platform-console-standalone-1.14.3.jar;." testes/*.java

# Executar a suíte de testes de integração
java -jar lib/junit-platform-console-standalone-1.14.3.jar execute --class-path "testes;." --select-class LabirintoIntegracaoTest
```

### Status Atual da Suíte de Testes

####  Testes de Integração (`testes/LabirintoIntegracaoTest.java`) — **4/4 Aprovados**
| Cenário / Método de Teste | Componentes Envolvidos | Descrição / Validação | Status |
| :--- | :--- | :--- | :--- |
| `deveAdicionarPontosAoColetarTesouro()` | `Tesouro` e `Aventureiro` | Valida a aplicação do efeito do tesouro e o incremento correto na pontuação do aventureiro. | **Aprovado** |
| `deveDestruirParedeAoUsarPoder()` | `Aventureiro` e `char[][]` (Labirinto) | Verifica se o poder remove uma parede adjacente (`#` $\rightarrow$ `.`) e decrementa os usos disponíveis. | **Aprovado** |
| `naoDeveConsumirPoderQuandoNaoHaParedeAdjacente()` | `Aventureiro` e `char[][]` (Labirinto) | Garante que o uso do poder sem paredes adjacentes retorna `false` e preserva os usos. | **Aprovado** |
| `deveEncerrarPartidaERegistrarPontuacaoAoEncontrarPerigo()` | `Labirinto`, `Aventureiro`, `Perigo` e `RankingEntry` | Valida o encerramento da partida e o registro automático da pontuação no ranking ao colidir com um perigo. | **Aprovado** |

####  Testes Unitários & Análise de Regressão
* **Testes Unitários:** Em desenvolvimento (foco nas classes isoladas `Posicao`, `Tesouro`, `Perigo` e `Aventureiro`, cobrindo cenários válidos e inválidos).
* **Análise de Regressão:** Em andamento utilizando o histórico de commits do Git para comparação de comportamento entre versões.

---

##  Achados dos Testes Exploratórios e Análise Estática

Durante a execução exploratória e inspeção do código-fonte (`Labirinto.java`), foram documentados os seguintes comportamentos e oportunidades de melhoria:

1. **Duplicidade de Tratamento de Teclado (`Code Smell - Duplicated Code`):** A tecla `P` (uso de poder) é tratada simultaneamente via `KeyListener` e `InputMap`/`ActionMap`, provocando a exibição duplicada da caixa de diálogo quando os usos de poder se esgotam.
2. **Sobreposição entre Tesouro e Perigo:** O método `gerarLabirinto()` não impede que um `Perigo` seja instanciado na mesma coordenada de um `Tesouro`, podendo causar `Game Over` inevitável ao tentar coletar o item.
3. **Ordem Fixa de Destruição de Paredes:** O método `usarPoder()` verifica direções adjacentes em ordem fixa (`cima`, `baixo`, `esquerda`, `direita`), podendo destruir uma parede diferente da desejada pelo jogador e bloquear o acesso a tesouros cercados.
4. **Atualização Visual Assíncrona:** A caixa de diálogo `"Parede destruída!"` é exibida antes da repintura da tela (`repaint()`).
5. **Usabilidade (Melhorias):** Ausência de instruções dos comandos na tela inicial/jogo e exibição da pontuação apenas no ranking após o fim da partida.
