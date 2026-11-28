package biblioteca;

/** Interface 1: como um Item vira linha de texto e vice-versa. */
public interface Formatador {
    String formatar(Item item);
    Item interpretar(String linha);
    String extensao();
}
