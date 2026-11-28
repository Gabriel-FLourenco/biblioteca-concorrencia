package biblioteca;

import java.time.LocalDate;
import java.util.List;

public class Livro extends Item {
    private final int paginas;

    public Livro(int id, String titulo, double valor, List<String> generos,
                 LocalDate data, int copias, int paginas) {
        super(id, titulo, valor, generos, data, copias);
        if (paginas <= 0) throw new IllegalArgumentException("paginas invalidas");
        this.paginas = paginas;
    }

    @Override public TipoItem getTipo() { return TipoItem.LIVRO; }
    @Override public int getExtra() { return paginas; }

    // Livro: 1% do valor por dia de atraso. 
    @Override public double calcularMulta(int diasAtraso) {
        return getValorBase() * 0.01 * Math.max(0, diasAtraso);
    }
}
