package biblioteca;

public class FormatadorPipe extends FormatadorDelimitado {
    public FormatadorPipe() { super('|'); }
    @Override public String extensao() { return ".txt"; }
}
