import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.Dialog;
import java.awt.Window;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

class LabirintoIntegracaoTest {

    @Test
    void deveAdicionarPontosAoColetarTesouro() {

        // Preparação
        Posicao inicio = new Posicao(0, 0);
        Aventureiro jogador = new Aventureiro("Jogador", inicio);

        Tesouro tesouro = new Tesouro("Tesouro1", new Posicao(0, 1), 100);

        // Execução
        tesouro.efeito(jogador);

        // Verificação
        assertEquals(100, jogador.getPontos());
    }
    @Test
void deveDestruirParedeAoUsarPoder() {

    // Preparação
    Posicao inicio = new Posicao(1, 1);
    Aventureiro jogador = new Aventureiro("Jogador", inicio);

    char[][] labirinto = {
        {'.', '#', '.'},
        {'.', 'P', '.'},
        {'.', '.', '.'}
    };

    // Execução
    boolean resultado = jogador.usarPoder(labirinto);

    // Verificação
    assertEquals(true, resultado);
    assertEquals('.', labirinto[0][1]);
    assertEquals(1, jogador.getUsosDePoder());
}
@Test
void naoDeveConsumirPoderQuandoNaoHaParedeAdjacente() {

    // Preparação
    Posicao inicio = new Posicao(1, 1);
    Aventureiro jogador = new Aventureiro("Jogador", inicio);

    char[][] labirinto = {
        {'.', '.', '.'},
        {'.', 'P', '.'},
        {'.', '.', '.'}
    };

    // Execução
    boolean resultado = jogador.usarPoder(labirinto);

    // Verificação
    assertEquals(false, resultado);
    assertEquals(2, jogador.getUsosDePoder());
}

@Test
void deveEncerrarPartidaERegistrarPontuacaoAoEncontrarPerigo() throws Exception {

    SwingUtilities.invokeAndWait(() -> {
        Labirinto jogo = null;
        Timer timer = null;

        try {
            // Preparação do jogo
            jogo = new Labirinto();

            Aventureiro jogador = new Aventureiro(
                "Jogador", new Posicao(0, 0)
            );

            Tesouro tesouro = new Tesouro(
                "Tesouro1", new Posicao(0, 0), 100
            );

            tesouro.efeito(jogador);

            char[][] estrutura = new char[10][10];

            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    estrutura[i][j] = '.';
                }
            }

            ArrayList<Perigo> perigos = new ArrayList<>();
            perigos.add(new Perigo(new Posicao(0, 1), 50));

            // Configuração dos campos privados
            definirCampo(jogo, "jogador", jogador);
            definirCampo(jogo, "estrutura", estrutura);
            definirCampo(jogo, "perigos", perigos);
            definirCampo(jogo, "tesouros", new ArrayList<Tesouro>());
            definirCampo(jogo, "emJogo", true);

            // Fecha automaticamente a mensagem de Game Over
            timer = new Timer(500, e -> {
                for (Window janela : Window.getWindows()) {
                    if (janela instanceof Dialog dialog
                        && "Game Over".equals(dialog.getTitle())) {
                        dialog.dispose();
                    }
                }
            });

            timer.setRepeats(false);
            timer.start();

            // Execução
            jogo.moverJogador(0, 1);

            // Verificações
            assertEquals(false, obterCampo(jogo, "emJogo"));

            ArrayList<RankingEntry> ranking =
                (ArrayList<RankingEntry>) obterCampo(jogo, "ranking");

            assertEquals(1, ranking.size());
            assertEquals("Jogador", ranking.get(0).nome);
            assertEquals(100, ranking.get(0).pontos);

        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (timer != null) {
                timer.stop();
            }
            if (jogo != null) {
                jogo.dispose();
            }
        }
    });
}

private void definirCampo(Object objeto, String nome, Object valor)
        throws Exception {
    Field campo = objeto.getClass().getDeclaredField(nome);
    campo.setAccessible(true);
    campo.set(objeto, valor);
}

private Object obterCampo(Object objeto, String nome)
        throws Exception {
    Field campo = objeto.getClass().getDeclaredField(nome);
    campo.setAccessible(true);
    return campo.get(objeto);
}

}
