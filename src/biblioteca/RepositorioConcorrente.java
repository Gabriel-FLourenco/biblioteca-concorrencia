package biblioteca;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Versao com ReentrantReadWriteLock: varias buscas em paralelo (read lock),
 * adicionar/remover exclusivos (write lock). "Verificar e inserir" acontece
 * dentro de UMA secao critica, evitando a condicao de corrida check-then-act.
 */
public class RepositorioConcorrente implements Repositorio {
    private final Map<Integer, Item> dados = new HashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    @Override public boolean adicionar(Item item) {
        lock.writeLock().lock();
        try { return dados.putIfAbsent(item.getId(), item) == null; }
        finally { lock.writeLock().unlock(); }
    }
    @Override public boolean remover(int id) {
        lock.writeLock().lock();
        try { return dados.remove(id) != null; }
        finally { lock.writeLock().unlock(); }
    }
    @Override public Optional<Item> buscar(int id) {
        lock.readLock().lock();
        try { return Optional.ofNullable(dados.get(id)); }
        finally { lock.readLock().unlock(); }
    }
    @Override public int tamanho() {
        lock.readLock().lock();
        try { return dados.size(); }
        finally { lock.readLock().unlock(); }
    }
    @Override public void carregar(Collection<? extends Item> itens) {
        lock.writeLock().lock();
        try { dados.clear(); for (Item i : itens) dados.put(i.getId(), i); }
        finally { lock.writeLock().unlock(); }
    }
    @Override public void salvar(Path destino, Formatador f) throws IOException {
        List<Item> copia;                       // snapshot rapido sob lock;
        lock.readLock().lock();                 // a escrita em disco acontece fora dele
        try { copia = new ArrayList<>(dados.values()); }
        finally { lock.readLock().unlock(); }
        try (BufferedWriter w = Files.newBufferedWriter(destino)) {
            for (Item i : copia) { w.write(f.formatar(i)); w.newLine(); }
        }
    }
    @Override public String nome() { return "Concorrente (ReadWriteLock)"; }
}
