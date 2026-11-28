package biblioteca;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

/**
 * Gera arquivos de texto com 8 colunas:
 * tipo(enum), id(int), titulo(String), valor(double), generos(lista com ;),
 * dataAquisicao(LocalDate), copias(int), extra(int).
 *
 * Garantia de aleatoriedade por thread: o arquivo e dividido em BLOCOS de
 * TAM_BLOCO registros. O bloco b usa SEU PROPRIO SplittableRandom, semeado com
 * (seed XOR b * constante). Nenhum Random e compartilhado entre threads e o
 * resultado e identico (byte a byte) para 1, 2, 4 ou 8 threads e para a versao
 * sequencial, o que tambem serve para validar a versao concorrente.
 */
public class GeradorDados {
    public static final int TAM_BLOCO = 10_000;
    private static final long GOLDEN = 0x9E3779B97F4A7C15L;

    private static final String[] PALAVRAS = {"Sombra", "Rio", "Vento", "Cidade", "Segredo", "Jardim",
            "Noite", "Cristal", "Origem", "Mapa", "Fogo", "Lua", "Ponte", "Estrela", "Memoria", "Casa",
            "Deserto", "Mar", "Ouro", "Silencio", "Torre", "Caminho", "Ilha", "Reino"};
    private static final String[] GENEROS = {"Romance", "Ficcao", "Ciencia", "Historia", "Aventura",
            "Terror", "Biografia", "Tecnologia", "Poesia", "Infantil"};

    // Gera o item de indice id usando o Random recebido (do bloco). 
    static Item gerarItem(int id, SplittableRandom r) {
        TipoItem tipo = TipoItem.values()[r.nextInt(TipoItem.values().length)];
        String titulo = PALAVRAS[r.nextInt(PALAVRAS.length)] + " " + PALAVRAS[r.nextInt(PALAVRAS.length)] + " " + id;
        double valor = (500 + r.nextInt(9500)) / 100.0;
        int ng = 1 + r.nextInt(3);
        List<String> generos = new ArrayList<>(ng);
        for (int k = 0; k < ng; k++) generos.add(GENEROS[r.nextInt(GENEROS.length)]);
        LocalDate data = LocalDate.of(2000, 1, 1).plusDays(r.nextInt(9000));
        int copias = 1 + r.nextInt(5);
        int extra = switch (tipo) {
            case LIVRO -> 50 + r.nextInt(1150);
            case REVISTA -> 1 + r.nextInt(500);
            case DVD -> 30 + r.nextInt(210);
        };
        return FabricaItens.criar(tipo, id, titulo, valor, generos, data, copias, extra);
    }

    private static String gerarBloco(int bloco, long total, long seed, Formatador f) {
        SplittableRandom r = new SplittableRandom(seed ^ (bloco * GOLDEN));   // gerador PROPRIO do bloco
        long ini = (long) bloco * TAM_BLOCO;
        long fim = Math.min(total, ini + TAM_BLOCO);
        StringBuilder sb = new StringBuilder((int) ((fim - ini) * 90));
        for (long id = ini; id < fim; id++) sb.append(f.formatar(gerarItem((int) id, r))).append('\n');
        return sb.toString();
    }

    private static int numBlocos(long total) { return (int) ((total + TAM_BLOCO - 1) / TAM_BLOCO); }

    public void gerarSequencial(Path destino, long total, long seed, Formatador f) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(destino)) {
            for (int b = 0; b < numBlocos(total); b++) w.write(gerarBloco(b, total, seed, f));
        }
    }

    public void gerarConcorrente(Path destino, long total, long seed, int threads, Formatador f)
            throws IOException, InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try (BufferedWriter w = Files.newBufferedWriter(destino)) {
            Deque<Future<String>> fila = new ArrayDeque<>();
            int janela = threads * 4;                       // limita memoria pendente
            for (int b = 0; b < numBlocos(total); b++) {
                final int bloco = b;
                fila.add(pool.submit(() -> gerarBloco(bloco, total, seed, f)));
                if (fila.size() >= janela) w.write(fila.poll().get());   // grava na ORDEM dos blocos
            }
            while (!fila.isEmpty()) w.write(fila.poll().get());
        } finally {
            pool.shutdown();
        }
    }
}
