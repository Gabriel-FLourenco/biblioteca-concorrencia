package biblioteca.atores;

import biblioteca.Formatador;
import biblioteca.Item;
import org.apache.pekko.actor.typed.ActorRef;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;

/**
 * Interface comum de todas as mensagens do RepositorioActor.
 * Cada comando e um record (IMUTAVEL) que implementa Comando; o ator decide o que fazer
 * conforme o tipo real da mensagem (polimorfismo). Quando ha resposta, a mensagem
 * carrega o ActorRef de quem pergunta (padrao ask).
 */
public interface Comando {
    record Adicionar(Item item, ActorRef<Boolean> respondeA) implements Comando {}
    record Remover(int id, ActorRef<Boolean> respondeA) implements Comando {}
    record Buscar(int id, ActorRef<Optional<Item>> respondeA) implements Comando {}
    record Tamanho(ActorRef<Integer> respondeA) implements Comando {}
    record Carregar(Collection<? extends Item> itens, ActorRef<Boolean> respondeA) implements Comando {}
    record Salvar(Path destino, Formatador formatador, ActorRef<Boolean> respondeA) implements Comando {}
}
