package biblioteca.atores;

import biblioteca.Formatador;
import biblioteca.Item;
import biblioteca.Repositorio;
import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.javadsl.AskPattern;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;

/**
 * Fachada que implementa a MESMA interface Repositorio, mas que so conversa com o ator
 * por mensagens (ask). Nenhum lock neste codigo. Quem chama (menu, simulacao) nao sabe
 * se por tras ha locks ou atores.
 */
public class RepositorioAtores implements Repositorio {
    private static final Duration TIMEOUT = Duration.ofSeconds(60);
    private final ActorSystem<Comando> sistema;

    public RepositorioAtores() {
        this.sistema = ActorSystem.create(RepositorioActor.create(), "biblioteca");
    }

    private <R> R perguntar(Function<ActorRef<R>, Comando> fabricaDaMensagem) {
        // AskPattern.ask pede o Function do Pekko (japi), nao o do java.util: a lambda converte.
        CompletionStage<R> resposta = AskPattern.<Comando, R>ask(
                sistema, ref -> fabricaDaMensagem.apply(ref), TIMEOUT, sistema.scheduler());
        return resposta.toCompletableFuture().join();
    }

    @Override public boolean adicionar(Item item) {
        return this.<Boolean>perguntar(r -> new Comando.Adicionar(item, r));
    }
    @Override public boolean remover(int id) {
        return this.<Boolean>perguntar(r -> new Comando.Remover(id, r));
    }
    @Override public Optional<Item> buscar(int id) {
        return this.<Optional<Item>>perguntar(r -> new Comando.Buscar(id, r));
    }
    @Override public int tamanho() {
        return this.<Integer>perguntar(Comando.Tamanho::new);
    }
    @Override public void carregar(Collection<? extends Item> itens) {
        List<Item> copia = List.copyOf(itens);               // mensagem imutavel
        this.<Boolean>perguntar(r -> new Comando.Carregar(copia, r));
    }
    @Override public void salvar(Path destino, Formatador f) throws IOException {
        boolean ok = this.<Boolean>perguntar(r -> new Comando.Salvar(destino, f, r));
        if (!ok) throw new IOException("falha ao gravar " + destino);
    }
    @Override public String nome() { return "Atores (Pekko)"; }

    @Override public void fechar() {
        sistema.terminate();
        sistema.getWhenTerminated().toCompletableFuture().join();
    }
}
