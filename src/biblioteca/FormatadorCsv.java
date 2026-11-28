package biblioteca;

public class FormatadorCsv extends FormatadorDelimitado {
    public FormatadorCsv() { super(','); }
    @Override public String extensao() { return ".csv"; }
}
