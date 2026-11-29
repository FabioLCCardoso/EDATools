import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MazeRouter {
    static final int TAM = 30;
    static final int[][] DIRECOES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    record Posicao(int linha, int coluna) {}
    record Mapa(char[][] grade, Posicao origem, Posicao destino) {}

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: java MazeRouter.java arquivo.txt");
            System.exit(1);
        }
        try {
            Mapa mapa = lerMapa(Path.of(args[0]));
            imprimirResultado(mapa, buscarCaminho(mapa));
        } catch (IOException | IllegalArgumentException erro) {
            System.err.println("Erro ao ler o mapa: " + erro.getMessage());
            System.exit(1);
        }
    }
    //Le o txt, monta a matriz e guarda as posições S e T, Valida se o mapa está correto (dimensoes, simbolos, S e T) 
    static Mapa lerMapa(Path arquivo) throws IOException {
        List<String> linhas = Files.readAllLines(arquivo);
        if (linhas.size() != TAM) {
            throw new IllegalArgumentException("O mapa deve ter 30 linhas.");
        }
        char[][] grade = new char[TAM][TAM];
        Posicao origem = null;
        Posicao destino = null;
        for (int l = 0; l < TAM; l++) {
            String linha = linhas.get(l);
            // O exemplo tem um espaço extra depois da última coluna.
            if (linha.length() < TAM || !linha.substring(TAM).isBlank()) {
                throw new IllegalArgumentException("Esperadas 30 colunas na linha " + (l + 1));
            }
            for (int c = 0; c < TAM; c++) {
                char simbolo = linha.charAt(c);
                grade[l][c] = simbolo;
                switch (simbolo) {
                    case 'S' -> {
                        if (origem != null) throw new IllegalArgumentException("S repetido.");
                        origem = new Posicao(l, c);
                    }
                    case 'T' -> {
                        if (destino != null) throw new IllegalArgumentException("T repetido.");
                        destino = new Posicao(l, c);
                    }
                    case ' ', 'X' -> { }
                    default -> throw new IllegalArgumentException(
                        "Símbolo inválido na linha " + (l + 1) + ", coluna " + (c + 1));
                }
            }
        }
        if (origem == null || destino == null) {
            throw new IllegalArgumentException("O mapa precisa de um S e um T.");
        }
        return new Mapa(grade, origem, destino);
    }
    //BFS começando no S, Quando encontra T chama a reconstruirCaminho.
    static List<Posicao> buscarCaminho(Mapa mapa) {
        ArrayDeque<Posicao> fila = new ArrayDeque<>();
        Posicao[][] anterior = new Posicao[TAM][TAM];
        Posicao inicio = mapa.origem();
        // A própria origem como predecessor indica que ela já foi visitada.
        anterior[inicio.linha()][inicio.coluna()] = inicio;
        fila.addLast(inicio);
        while (!fila.isEmpty()) {
            Posicao atual = fila.removeFirst();
            if (atual.equals(mapa.destino())) {
                return reconstruirCaminho(anterior, inicio, atual);
            }
            for (int[] direcao : DIRECOES) {
                int l = atual.linha() + direcao[0];
                int c = atual.coluna() + direcao[1];
                if (l < 0 || l >= TAM || c < 0 || c >= TAM) continue;
                if (mapa.grade()[l][c] == 'X' || anterior[l][c] != null) continue;
                anterior[l][c] = atual;
                fila.addLast(new Posicao(l, c));
            }
        }
        return List.of();
    }
    //Começa em T e consulta a matriz anterior para voltar até S, uma célula por vez e inverte a lista antes de devolver.
    static List<Posicao> reconstruirCaminho(Posicao[][] anterior, Posicao inicio, Posicao fim) {
        List<Posicao> caminho = new ArrayList<>();
        Posicao atual = fim;
        while (!atual.equals(inicio)) {
            caminho.add(atual);
            atual = anterior[atual.linha()][atual.coluna()];
        }
        caminho.add(inicio);
        Collections.reverse(caminho);
        return caminho;
    }

    static void imprimirResultado(Mapa mapa, List<Posicao> caminho) {
        char[][] saida = new char[TAM][];
        for (int l = 0; l < TAM; l++) saida[l] = mapa.grade()[l].clone();
        for (Posicao p : caminho) {
            if (saida[p.linha()][p.coluna()] == ' ') saida[p.linha()][p.coluna()] = '*';
        }
        for (char[] linha : saida) System.out.println(linha);
        if (caminho.isEmpty()) {
            System.out.println("Sem caminho entre S e T.");
        } else {
            System.out.println("Comprimento: " + (caminho.size() - 1) + " passos.");
        }
    }
}

