package biblioteca;

import java.time.LocalDate;
import java.util.List;

public class Revista extends Item {
    private final int edicao;

    public Revista(int id, String titulo, double valor, List<String> generos,
                   LocalDate data, int copias, int edicao) {
        super(id, titulo, valor, generos, data, copias);
        if (edicao <= 0) throw new IllegalArgumentException("edicao invalida");
        this.edicao = edicao;
    }

    @Override public TipoItem getTipo() { return TipoItem.REVISTA; }
    @Override public int getExtra() { return edicao; }

    /** Revista: 2% do valor por dia, limitada a 50% do valor. */
    @Override public double calcularMulta(int diasAtraso) {
        return Math.min(getValorBase() * 0.5, getValorBase() * 0.02 * Math.max(0, diasAtraso));
    }

    /** Revista nunca empresta o ultimo exemplar (fica para consulta). */
    @Override public boolean emprestar() {
        if (getCopias() <= 1) return false;
        return super.emprestar();
    }
}
