package biblioteca;

// Medicao com System.nanoTime(), descartando aquecimento (JIT) e reportando media e desvio. 
public final class Benchmark {
    private Benchmark() {}

    @FunctionalInterface public interface Tarefa { void executar() throws Exception; }
    public record Resultado(double mediaMs, double desvioMs) {
        @Override public String toString() { return String.format("%9.1f +- %-7.1f", mediaMs, desvioMs); }
    }

    public static Resultado medir(int aquecimento, int repeticoes, Tarefa t) throws Exception {
        for (int i = 0; i < aquecimento; i++) t.executar();          // descartadas
        double[] ms = new double[repeticoes];
        for (int i = 0; i < repeticoes; i++) {
            long ini = System.nanoTime();
            t.executar();
            ms[i] = (System.nanoTime() - ini) / 1e6;
        }
        double media = 0; for (double v : ms) media += v; media /= repeticoes;
        double var = 0; for (double v : ms) var += (v - media) * (v - media);
        return new Resultado(media, repeticoes > 1 ? Math.sqrt(var / (repeticoes - 1)) : 0);
    }
}
