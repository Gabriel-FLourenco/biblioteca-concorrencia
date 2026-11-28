package biblioteca;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * N clientes concorrentes executam, no total, opsTotal operacoes misturadas
 * (50% buscar, 25% adicionar, 25% remover) sobre o MESMO Repositorio.
 * Consistencia: tamanhoFinal == tamanhoInicial + adicionados - removidos.
 */
public final class Simulacao {
    private Simulacao() {}

    public record Resultado(int inicial, int fim, long add, long rem, long buscas, long buscasOk,
                            boolean consistente, double ms) {}

    public static Resultado executar(Repositorio repo, List<Item> iniciais, int clientes,
                                     long opsTotal, long seed) throws Exception {
        repo.carregar(iniciais);
        final int inicial = repo.tamanho();
        int max = 0;
        for (Item i : iniciais) max = Math.max(max, i.getId());
        final int maxId = max;
        final AtomicInteger proximoId = new AtomicInteger(maxId + 1);
        LongAdder add = new LongAdder(), rem = new LongAdder(), bus = new LongAdder(), busOk = new LongAdder();

        ExecutorService pool = Executors.newFixedThreadPool(clientes);
        CountDownLatch largada = new CountDownLatch(1);
        List<Future<?>> fs = new ArrayList<>();
        long porCliente = opsTotal / clientes;
        for (int c = 0; c < clientes; c++) {
            final long s = seed + c;
            fs.add(pool.submit(() -> {
                SplittableRandom r = new SplittableRandom(s);          // um gerador por cliente
                largada.await();
                for (long k = 0; k < porCliente; k++) {
                    int op = r.nextInt(100);
                    if (op < 50) {
                        bus.increment();
                        if (repo.buscar(r.nextInt(maxId + 1)).isPresent()) busOk.increment();
                    } else if (op < 75) {
                        int id = proximoId.getAndIncrement();          // id unico por cliente
                        Item novo = FabricaItens.criar(TipoItem.values()[id % 3], id, "Novo " + id, 19.9,
                                List.of("Romance"), LocalDate.of(2026, 1, 1), 2, 100);
                        if (repo.adicionar(novo)) add.increment();
                    } else {
                        if (repo.remover(r.nextInt(maxId + 1))) rem.increment();
                    }
                }
                return null;
            }));
        }
        long ini = System.nanoTime();
        largada.countDown();
        for (Future<?> f : fs) f.get();
        double ms = (System.nanoTime() - ini) / 1e6;
        pool.shutdown();

        int fim = repo.tamanho();
        boolean ok = fim == inicial + add.sum() - rem.sum();
        return new Resultado(inicial, fim, add.sum(), rem.sum(), bus.sum(), busOk.sum(), ok, ms);
    }
}
