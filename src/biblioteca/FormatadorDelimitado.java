package biblioteca;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

// Classe ABSTRATA que implementa a logica comum; as subclasses so escolhem o separador. 
public abstract class FormatadorDelimitado implements Formatador {
    private final String sep;
    private final Pattern splitter;

    protected FormatadorDelimitado(char separador) {
        this.sep = String.valueOf(separador);
        this.splitter = Pattern.compile(Pattern.quote(sep));
    }

    @Override
    public String formatar(Item i) {
        return i.getTipo().name() + sep + i.getId() + sep + i.getTitulo() + sep
                + i.getValorBaseParaArquivo() + sep + String.join(";", i.getGeneros()) + sep
                + i.getDataAquisicao() + sep + i.getCopias() + sep + i.getExtra();
    }

    @Override
    public Item interpretar(String linha) {
        String[] c = splitter.split(linha, -1);
        if (c.length != 8) throw new IllegalArgumentException("linha com " + c.length + " colunas: " + linha);
        List<String> generos = Arrays.asList(c[4].split(";"));
        return FabricaItens.criar(TipoItem.valueOf(c[0]), Integer.parseInt(c[1]), c[2],
                Double.parseDouble(c[3]), generos, LocalDate.parse(c[5]),
                Integer.parseInt(c[6]), Integer.parseInt(c[7]));
    }
}
