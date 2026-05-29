// Classe que representa um produto do estoque
public class Produto {

    // Atributos do produto
    private String nome;
    private int quantidade;

    // Construtor: cria um produto com nome e quantidade
    public Produto(String nome, int quantidade) {
        this.nome = nome;
        this.quantidade = quantidade;
    }

    // Retorna o nome do produto
    public String getNome() {
        return nome;
    }

    // Retorna a quantidade do produto
    public int getQuantidade() {
        return quantidade;
    }

    // Altera a quantidade do produto
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
}