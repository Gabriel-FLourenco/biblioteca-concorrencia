package biblioteca;

import java.time.LocalDate;
import java.util.List;

public class Dvd extends Item {
    private final int duracaoMin;

    public Dvd(int id, String titulo, double valor, List<String> generos,
               LocalDate data, int copias, int duracaoMin) {
        super(id, titulo, valor, generos, data, copias);
        if (duracaoMin <= 0) throw new IllegalArgumentException("duracao invalida");
        this.duracaoMin = duracaoMin;
    }

    @Override public TipoItem getTipo() { return TipoItem.DVD; }
    @Override public int getExtra() { return duracaoMin; }

    /** DVD: 5% do valor por dia, sem limite. */
    @Override public double calcularMulta(int diasAtraso) {
        return getValorBase() * 0.05 * Math.max(0, diasAtraso);
    }
}
