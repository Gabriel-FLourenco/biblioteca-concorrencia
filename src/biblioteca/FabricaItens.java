package biblioteca;

import java.time.LocalDate;
import java.util.List;

// Unico lugar que conhece as classes concretas; o resto do sistema usa Item. 
public final class FabricaItens {
    private FabricaItens() {}

    public static Item criar(TipoItem tipo, int id, String titulo, double valor,
                             List<String> generos, LocalDate data, int copias, int extra) {
        return switch (tipo) {
            case LIVRO -> new Livro(id, titulo, valor, generos, data, copias, extra);
            case REVISTA -> new Revista(id, titulo, valor, generos, data, copias, extra);
            case DVD -> new Dvd(id, titulo, valor, generos, data, copias, extra);
        };
    }
}
