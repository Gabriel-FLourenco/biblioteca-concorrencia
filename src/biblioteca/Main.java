package biblioteca;

import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Uso: java biblioteca.Main <comando>
 *   etapa1   gera os 4 arquivos e compara sequencial x 1/2/4/8 threads
 *   etapa2   le os 4 arquivos e compara sequencial x 1/2/4/8 threads
 *   etapa3   modo simulacao (N clientes) sobre os repositorios
 *   menu     menu interativo (adicionar, remover, buscar, salvar)
 * Tamanhos (registros) ajustaveis: -Dpequeno= -Dmedio= -Dgrande= -Dgigante= ; -Daquec= -Drep=
 */
public class Main {
    static final Path DIR = Paths.get("dados");
    static final int[] THREADS = {1, 2, 4, 8};
    static final String[] NOMES = {"pequeno", "medio", "grande", "gigante"};
    static final long[] TAMANHOS = {
            Long.getLong("pequeno", 1_000L), Long.getLong("medio", 100_000L),
            Long.getLong("grande", 1_000_000L), Long.getLong("gigante", 3_000_000L)};
    static final int AQUEC = Integer.getInteger("aquec", 2);
    static final int REP = Integer.getInteger("rep", 5);
    static final long SEED = 42L;
    static final Formatador FMT = new FormatadorCsv();

    public static void main(String[] args) throws Exception {
        Files.createDirectories(DIR);
        String cmd = args.length > 0 ? args[0] : "menu";
        switch (cmd) {
            case "etapa1" -> etapa1();
            case "etapa2" -> etapa2();
            case "etapa3" -> etapa3();
            case "menu" -> menu();
            default -> System.out.println("Comandos: etapa1 | etapa2 | etapa3 | menu");
        }
    }

    static Path arquivo(int i) { return DIR.resolve(NOMES[i] + FMT.extensao()); }

    static void cabecalho(String titulo) {
        System.out.println("\n=== " + titulo + " === (aquecimento=" + AQUEC + ", repeticoes=" + REP
                + ", CPUs=" + Runtime.getRuntime().availableProcessors() + ")");
        System.out.printf("%-9s %10s | %-18s", "arquivo", "registros", "sequencial(ms)");
        for (int t : THREADS) System.out.printf(" | %-18s %-7s", t + " thr(ms)", "speedup");
        System.out.println();
    }

    // Etapa 1 
    static void etapa1() throws Exception {
        GeradorDados g = new GeradorDados();
        cabecalho("ETAPA 1: geracao de dados");
        for (int i = 0; i < NOMES.length; i++) {
            final Path p = arquivo(i);
            final long n = TAMANHOS[i];
            Benchmark.Resultado seq = Benchmark.medir(AQUEC, REP, () -> g.gerarSequencial(p, n, SEED, FMT));
            System.out.printf("%-9s %10d | %-18s", NOMES[i], n, seq);
            for (int t : THREADS) {
                Benchmark.Resultado r = Benchmark.medir(AQUEC, REP, () -> g.gerarConcorrente(p, n, SEED, t, FMT));
                System.out.printf(" | %-18s %6.2fx", r, seq.mediaMs() / r.mediaMs());
            }
            System.out.println("  (" + Files.size(p) / 1024 + " KB)");
        }
    }

    // Etapa 2
    static void etapa2() throws Exception {
        LeitorArquivo leitor = new LeitorArquivo();
        cabecalho("ETAPA 2: leitura e construcao dos objetos");
        for (int i = 0; i < NOMES.length; i++) {
            final Path p = arquivo(i);
            if (!Files.exists(p)) { System.out.println("faltando " + p + " (rode etapa1)"); return; }
            Benchmark.Resultado seq = Benchmark.medir(AQUEC, REP, () -> leitor.lerSequencial(p, FMT));
            System.out.printf("%-9s %10d | %-18s", NOMES[i], TAMANHOS[i], seq);
            for (int t : THREADS) {
                Benchmark.Resultado r = Benchmark.medir(AQUEC, REP, () -> leitor.lerParalelo(p, FMT, t));
                System.out.printf(" | %-18s %6.2fx", r, seq.mediaMs() / r.mediaMs());
            }
            System.out.println();
        }
        List<Item> amostra = leitor.lerParalelo(arquivo(0), FMT, 4);
        Map<String, Long> porClasse = new TreeMap<>();
        for (Item it : amostra) porClasse.merge(it.getClass().getSimpleName(), 1L, Long::sum);
        System.out.println("List<Item> do arquivo pequeno por classe real: " + porClasse);
    }

    // Etapa 3 
    // Cria o repositorio de atores por reflexao: sem o Pekko no classpath o resto continua compilando.
    static Repositorio criarAtores() {
        try {
            return (Repositorio) Class.forName("biblioteca.atores.RepositorioAtores")
                    .getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError e) {
            System.out.println("(Pekko indisponivel no classpath: rode com Maven para incluir a versao de atores)");
            return null;
        }
    }

    static void linhaSimulacao(Repositorio repo, int clientes, double baseMs, List<Item> iniciais, long ops) throws Exception {
        Benchmark.Resultado r = Benchmark.medir(AQUEC, REP, () -> Simulacao.executar(repo, iniciais, clientes, ops, SEED));
        Simulacao.Resultado s = Simulacao.executar(repo, iniciais, clientes, ops, SEED);
        System.out.printf("%-30s clientes=%d : %s ms  speedup vs seq=%.2fx  inicial=%d fim=%d (+%d -%d) consistente=%b%n",
                repo.nome(), clientes, r, baseMs / r.mediaMs(), s.inicial(), s.fim(), s.add(), s.rem(), s.consistente());
    }

    static void etapa3() throws Exception {
        Path p = arquivo(1);
        if (!Files.exists(p)) { System.out.println("rode etapa1 antes"); return; }
        List<Item> iniciais = new LeitorArquivo().lerParalelo(p, FMT, 4);
        long ops = Long.getLong("ops", 2_000_000L);
        System.out.println("\n=== ETAPA 3: simulacao (" + iniciais.size() + " itens iniciais, " + ops
                + " operacoes no total, 50% buscar / 25% adicionar / 25% remover) ===");

        Repositorio seq = new RepositorioSequencial();
        Benchmark.Resultado base = Benchmark.medir(AQUEC, REP, () -> Simulacao.executar(seq, iniciais, 1, ops, SEED));
        Simulacao.Resultado rb = Simulacao.executar(seq, iniciais, 1, ops, SEED);
        System.out.printf("%-30s clientes=1 : %s ms  consistente=%b%n", seq.nome(), base, rb.consistente());

        Repositorio locks = new RepositorioConcorrente();
        for (int c : THREADS) linhaSimulacao(locks, c, base.mediaMs(), iniciais, ops);

        Repositorio atores = criarAtores();                       // BONUS: locks x atores
        if (atores != null) {
            try { for (int c : THREADS) linhaSimulacao(atores, c, base.mediaMs(), iniciais, ops); }
            finally { atores.fechar(); }
        }
    }

    // Menu
    static void menu() throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Arquivo de dados [" + arquivo(0) + "]: ");
        String entrada = sc.nextLine().trim();
        Path p = entrada.isEmpty() ? arquivo(0) : Paths.get(entrada);
        if (!Files.exists(p)) { System.out.println("Arquivo nao existe. Rode 'etapa1' antes."); return; }

        System.out.print("Repositorio: 1) Sequencial  2) Concorrente (locks)  3) Atores (Pekko) [2]: ");
        String esc = sc.nextLine().trim();
        Repositorio repo = esc.equals("1") ? new RepositorioSequencial() : new RepositorioConcorrente();
        if (esc.equals("3")) { Repositorio a = criarAtores(); if (a != null) repo = a; }
        try {
            executarMenu(sc, repo, p);
        } finally {
            repo.fechar();
        }
    }

    static void executarMenu(Scanner sc, Repositorio repo, Path p) throws Exception {
        System.out.print("Formato: 1) CSV  2) Texto com '|' [1]: ");
        Formatador fmt = sc.nextLine().trim().equals("2") ? new FormatadorPipe() : new FormatadorCsv();

        long t0 = System.nanoTime();
        repo.carregar(new LeitorArquivo().lerParalelo(p, fmt, 4));
        System.out.printf("Carregado: %d itens em %.1f ms usando %s%n", repo.tamanho(), (System.nanoTime() - t0) / 1e6, repo.nome());

        while (true) {
            System.out.print("\n1) Adicionar  2) Remover  3) Buscar  4) Salvar  5) Tamanho  0) Sair > ");
            String op = sc.nextLine().trim();
            long ini = System.nanoTime();
            try {
                switch (op) {
                    case "1" -> {
                        System.out.print("tipo (LIVRO/REVISTA/DVD): "); TipoItem tipo = TipoItem.valueOf(sc.nextLine().trim().toUpperCase());
                        System.out.print("id: "); int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("titulo: "); String tit = sc.nextLine().trim();
                        System.out.print("valor: "); double v = Double.parseDouble(sc.nextLine().trim());
                        System.out.print("generos (separados por ;): "); List<String> g = Arrays.asList(sc.nextLine().trim().split(";"));
                        System.out.print("data (AAAA-MM-DD): "); LocalDate d = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("copias: "); int cp = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("paginas/edicao/duracao: "); int ex = Integer.parseInt(sc.nextLine().trim());
                        Item novo = FabricaItens.criar(tipo, id, tit, v, g, d, cp, ex);
                        ini = System.nanoTime();
                        System.out.println(repo.adicionar(novo) ? "Adicionado." : "Ja existe esse id.");
                    }
                    case "2" -> {
                        System.out.print("id: "); int id = Integer.parseInt(sc.nextLine().trim());
                        ini = System.nanoTime();
                        System.out.println(repo.remover(id) ? "Removido." : "Nao encontrado.");
                    }
                    case "3" -> {
                        System.out.print("id: "); int id = Integer.parseInt(sc.nextLine().trim());
                        ini = System.nanoTime();
                        Optional<Item> r = repo.buscar(id);
                        long fim = System.nanoTime();
                        r.ifPresentOrElse(
                                it -> System.out.println(it + String.format(" | multa de 10 dias: R$ %.2f", it.calcularMulta(10))),  // polimorfismo
                                () -> System.out.println("Nao encontrado."));
                        System.out.printf("Tempo: %.3f ms%n", (fim - ini) / 1e6);
                        continue;
                    }
                    case "4" -> {
                        System.out.print("arquivo de saida [dados/saida" + fmt.extensao() + "]: ");
                        String s = sc.nextLine().trim();
                        Path out = s.isEmpty() ? DIR.resolve("saida" + fmt.extensao()) : Paths.get(s);
                        ini = System.nanoTime();
                        repo.salvar(out, fmt);
                        System.out.println("Salvo em " + out);
                    }
                    case "5" -> System.out.println("Itens: " + repo.tamanho());
                    case "0" -> { return; }
                    default -> { System.out.println("Opcao invalida."); continue; }
                }
                System.out.printf("Tempo: %.3f ms%n", (System.nanoTime() - ini) / 1e6);
            } catch (RuntimeException e) {
                System.out.println("Entrada invalida: " + e.getMessage());
            }
        }
    }
}
