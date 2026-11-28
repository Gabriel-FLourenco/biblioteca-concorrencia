package biblioteca;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;

// Interface 2: o menu e a simulacao so conhecem esta interface (polimorfismo). 
public interface Repositorio {
    boolean adicionar(Item item);          // false se o id ja existe
    boolean remover(int id);               // false se nao existe
    Optional<Item> buscar(int id);
    int tamanho();
    void carregar(Collection<? extends Item> itens);
    void salvar(Path destino, Formatador formatador) throws IOException;
    String nome();

    // Libera recursos (so a versao com atores precisa: encerra o ActorSystem). 
    default void fechar() {}
}
