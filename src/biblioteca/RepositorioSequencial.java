package biblioteca;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Versao SEM sincronizacao: so e segura com uma unica thread. */
public class RepositorioSequencial implements Repositorio {
    private final Map<Integer, Item> dados = new HashMap<>();

    @Override public boolean adicionar(Item item) { return dados.putIfAbsent(item.getId(), item) == null; }
    @Override public boolean remover(int id) { return dados.remove(id) != null; }
    @Override public Optional<Item> buscar(int id) { return Optional.ofNullable(dados.get(id)); }
    @Override public int tamanho() { return dados.size(); }
    @Override public void carregar(Collection<? extends Item> itens) {
        dados.clear();
        for (Item i : itens) dados.put(i.getId(), i);
    }
    @Override public void salvar(Path destino, Formatador f) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(destino)) {
            for (Item i : dados.values()) { w.write(f.formatar(i)); w.newLine(); }
        }
    }
    @Override public String nome() { return "Sequencial (sem lock)"; }
}
