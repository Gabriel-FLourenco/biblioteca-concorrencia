package biblioteca;

import java.time.LocalDate;
import java.util.List;

/**
 * Superclasse ABSTRATA do acervo.
 * Encapsulamento em tres niveis:
 *  - private: todos os atributos (so acessiveis aqui dentro);
 *  - protected: getValorBase() e ajustarCopias() (visiveis para as subclasses);
 *  - public: a API usada pelo restante do sistema.
 */
public abstract class Item {
    private final int id;
    private final String titulo;
    private final double valorBase;
    private final List<String> generos;
    private final LocalDate dataAquisicao;
    private int copias;

    protected Item(int id, String titulo, double valorBase, List<String> generos,
                   LocalDate dataAquisicao, int copias) {
        if (id < 0) throw new IllegalArgumentException("id negativo: " + id);
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("titulo vazio");
        if (valorBase < 0) throw new IllegalArgumentException("valor negativo");
        if (generos == null || generos.isEmpty()) throw new IllegalArgumentException("sem generos");
        if (dataAquisicao == null) throw new IllegalArgumentException("data nula");
        if (copias < 0) throw new IllegalArgumentException("copias negativas");
        this.id = id;
        this.titulo = titulo;
        this.valorBase = valorBase;
        this.generos = List.copyOf(generos);
        this.dataAquisicao = dataAquisicao;
        this.copias = copias;
    }

    // ---- public ----
    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public List<String> getGeneros() { return generos; }
    public LocalDate getDataAquisicao() { return dataAquisicao; }
    public int getCopias() { return copias; }

    // Tenta emprestar um exemplar. Subclasses podem endurecer a regra (@Override). 
    public boolean emprestar() {
        if (copias <= 0) return false;
        ajustarCopias(-1);
        return true;
    }

    public void devolver() { ajustarCopias(+1); }

    // polimorfismo: cada subclasse define seu comportamento 
    public abstract TipoItem getTipo();
    public abstract double calcularMulta(int diasAtraso);
    // Coluna extra do registro (paginas, edicao ou duracao). 
    public abstract int getExtra();

    // Visibilidade de pacote: usado so pelos formatadores para gravar o valor. 
    double getValorBaseParaArquivo() { return valorBase; }

    // protected 
    protected double getValorBase() { return valorBase; }

    protected void ajustarCopias(int delta) {
        if (copias + delta < 0) throw new IllegalStateException("copias ficariam negativas");
        copias += delta;
    }

    @Override
    public String toString() {
        return getTipo() + "#" + id + " \"" + titulo + "\" " + generos + " copias=" + copias;
    }
}
