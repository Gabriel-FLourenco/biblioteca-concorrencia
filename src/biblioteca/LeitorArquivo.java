package biblioteca;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

// Le o arquivo e devolve List<Item> (superclasse): os objetos reais sao Livro/Revista/Dvd. */
public class LeitorArquivo {

    public List<Item> lerSequencial(Path arquivo, Formatador f) throws IOException {
        List<String> linhas = Files.readAllLines(arquivo);
        List<Item> itens = new ArrayList<>(linhas.size());
        for (String l : linhas) itens.add(f.interpretar(l));
        return itens;
    }

    /**
     * A leitura do disco continua sequencial (readAllLines); so o PARSING
     * (split, conversoes, criacao dos objetos) e dividido em blocos no ExecutorService.
     */
    public List<Item> lerParalelo(Path arquivo, Formatador f, int threads)
            throws IOException, InterruptedException, ExecutionException {
        List<String> linhas = Files.readAllLines(arquivo);
        int n = linhas.size();
        int tamBloco = Math.max(1, (n + threads * 4 - 1) / (threads * 4));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<List<Item>>> futuros = new ArrayList<>();
            for (int ini = 0; ini < n; ini += tamBloco) {
                final int a = ini, b = Math.min(n, ini + tamBloco);
                futuros.add(pool.submit(() -> {
                    List<Item> parcial = new ArrayList<>(b - a);
                    for (int i = a; i < b; i++) parcial.add(f.interpretar(linhas.get(i)));
                    return parcial;
                }));
            }
            List<Item> itens = new ArrayList<>(n);
            for (Future<List<Item>> fu : futuros) itens.addAll(fu.get());   // preserva a ordem
            return itens;
        } finally {
            pool.shutdown();
        }
    }
}
