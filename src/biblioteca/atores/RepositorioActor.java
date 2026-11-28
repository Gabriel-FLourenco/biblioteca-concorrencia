package biblioteca.atores;

import biblioteca.Item;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/*
 * UNICO DONO dos dados. O mapa e privado e so e tocado dentro dos handlers, que o Pekko
 * executa UMA mensagem por vez. Por isso nao ha lock, synchronized nem colecao concorrente:
 * a consistencia vem da arquitetura (caixa de correio sequencial).
 */
public class RepositorioActor extends AbstractBehavior<Comando> {
    private final Map<Integer, Item> dados = new HashMap<>();

    public static Behavior<Comando> create() {
        return Behaviors.setup(RepositorioActor::new);
    }

    private RepositorioActor(ActorContext<Comando> contexto) {
        super(contexto);
    }

    @Override
    public Receive<Comando> createReceive() {
        return newReceiveBuilder()
                .onMessage(Comando.Adicionar.class, this::aoAdicionar)
                .onMessage(Comando.Remover.class, this::aoRemover)
                .onMessage(Comando.Buscar.class, this::aoBuscar)
                .onMessage(Comando.Tamanho.class, this::aoTamanho)
                .onMessage(Comando.Carregar.class, this::aoCarregar)
                .onMessage(Comando.Salvar.class, this::aoSalvar)
                .build();
    }

    private Behavior<Comando> aoAdicionar(Comando.Adicionar m) {
        m.respondeA().tell(dados.putIfAbsent(m.item().getId(), m.item()) == null);
        return this;
    }

    private Behavior<Comando> aoRemover(Comando.Remover m) {
        m.respondeA().tell(dados.remove(m.id()) != null);
        return this;
    }

    private Behavior<Comando> aoBuscar(Comando.Buscar m) {
        m.respondeA().tell(Optional.ofNullable(dados.get(m.id())));
        return this;
    }

    private Behavior<Comando> aoTamanho(Comando.Tamanho m) {
        m.respondeA().tell(dados.size());
        return this;
    }

    private Behavior<Comando> aoCarregar(Comando.Carregar m) {
        dados.clear();
        for (Item i : m.itens()) dados.put(i.getId(), i);
        m.respondeA().tell(true);
        return this;
    }

    // Gravar em disco ocupa o ator durante a escrita (as outras mensagens esperam na fila).
    private Behavior<Comando> aoSalvar(Comando.Salvar m) {
        boolean ok = true;
        try (BufferedWriter w = Files.newBufferedWriter(m.destino())) {
            for (Item i : dados.values()) {
                w.write(m.formatador().formatar(i));
                w.newLine();
            }
        } catch (IOException e) {
            ok = false;
        }
        m.respondeA().tell(ok);
        return this;
    }
}
