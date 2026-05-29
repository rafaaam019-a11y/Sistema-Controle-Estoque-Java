import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

// Classe principal do sistema
public class SistemaControleEstoque extends JFrame {

    // Lista onde os produtos ficam armazenados na memória
    ArrayList<Produto> produtos = new ArrayList<>();

    // Campos da tela
    JTextField campoNome;
    JTextField campoQuantidade;

    // Tabela para mostrar os produtos
    JTable tabela;
    DefaultTableModel modelo;

    // Nome do arquivo onde os produtos serão salvos
    String arquivo = "estoque.txt";

    // Construtor da janela
    public SistemaControleEstoque() {
        setTitle("Sistema de Controle de Estoque");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Criação dos campos
        campoNome = new JTextField(20);
        campoQuantidade = new JTextField(10);

        // Criação dos botões
        JButton botaoAdicionar = new JButton("Adicionar");
        JButton botaoExcluir = new JButton("Excluir");
        JButton botaoBuscar = new JButton("Buscar");
        JButton botaoEditar = new JButton("Editar Quantidade");
        JButton botaoLimpar = new JButton("Limpar Tudo");

        // Painel superior da tela
        JPanel painelTopo = new JPanel(new GridLayout(4, 2, 5, 5));

        painelTopo.add(new JLabel("Nome do Produto:"));
        painelTopo.add(campoNome);

        painelTopo.add(new JLabel("Quantidade:"));
        painelTopo.add(campoQuantidade);

        painelTopo.add(botaoAdicionar);
        painelTopo.add(botaoExcluir);

        painelTopo.add(botaoBuscar);
        painelTopo.add(botaoEditar);

        // Modelo da tabela
        modelo = new DefaultTableModel();
        modelo.addColumn("Produto");
        modelo.addColumn("Quantidade");

        tabela = new JTable(modelo);

        // Adiciona os elementos na janela
        add(painelTopo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(botaoLimpar, BorderLayout.SOUTH);

        // Ações dos botões
        botaoAdicionar.addActionListener(e -> adicionarProduto());
        botaoExcluir.addActionListener(e -> excluirProduto());
        botaoBuscar.addActionListener(e -> buscarProduto());
        botaoEditar.addActionListener(e -> editarQuantidade());
        botaoLimpar.addActionListener(e -> limparTudo());

        // Carrega os produtos salvos no arquivo
        carregarArquivo();

        // Atualiza a tabela ao abrir o programa
        atualizarTabela();
    }

    // Método para adicionar produto
    public void adicionarProduto() {
        String nome = campoNome.getText();
        String quantidadeTexto = campoQuantidade.getText();

        if (nome.isEmpty() || quantidadeTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        int quantidade;

        try {
            quantidade = Integer.parseInt(quantidadeTexto);
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Digite apenas números na quantidade!");
            return;
        }

        produtos.add(new Produto(nome, quantidade));

        salvarArquivo();
        atualizarTabela();

        campoNome.setText("");
        campoQuantidade.setText("");
    }

    // Método para excluir produto selecionado
    public void excluirProduto() {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela!");
            return;
        }

        produtos.remove(linha);

        salvarArquivo();
        atualizarTabela();
    }

    // Método para buscar produto pelo nome
    public void buscarProduto() {
        String nome = JOptionPane.showInputDialog(this, "Digite o nome do produto:");

        if (nome == null || nome.isEmpty()) {
            return;
        }

        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getNome().equalsIgnoreCase(nome)) {
                tabela.setRowSelectionInterval(i, i);
                JOptionPane.showMessageDialog(this, "Produto encontrado!");
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Produto não encontrado!");
    }

    // Método para editar a quantidade
    public void editarQuantidade() {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela!");
            return;
        }

        String novaQuantidadeTexto = JOptionPane.showInputDialog(this, "Digite a nova quantidade:");

        if (novaQuantidadeTexto == null || novaQuantidadeTexto.isEmpty()) {
            return;
        }

        try {
            int novaQuantidade = Integer.parseInt(novaQuantidadeTexto);
            produtos.get(linha).setQuantidade(novaQuantidade);
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Digite apenas números!");
            return;
        }

        salvarArquivo();
        atualizarTabela();
    }

    // Método para limpar todo o estoque
    public void limparTudo() {
        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja apagar todo o estoque?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {
            produtos.clear();
            salvarArquivo();
            atualizarTabela();
        }
    }

    // Atualiza a tabela com os produtos da lista
    public void atualizarTabela() {
        modelo.setRowCount(0);

        for (Produto produto : produtos) {
            modelo.addRow(new Object[]{
                    produto.getNome(),
                    produto.getQuantidade()
            });
        }
    }

    // Salva os produtos no arquivo TXT
    public void salvarArquivo() {
        try {
            BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivo));

            for (Produto produto : produtos) {
                escritor.write(produto.getNome() + ";" + produto.getQuantidade());
                escritor.newLine();
            }

            escritor.close();

        } catch (IOException erro) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar arquivo!");
        }
    }

    // Carrega os produtos do arquivo TXT
    public void carregarArquivo() {
        File file = new File(arquivo);

        if (!file.exists()) {
            return;
        }

        try {
            BufferedReader leitor = new BufferedReader(new FileReader(arquivo));
            String linha;

            while ((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(";");

                if (dados.length == 2) {
                    String nome = dados[0];
                    int quantidade = Integer.parseInt(dados[1]);

                    produtos.add(new Produto(nome, quantidade));
                }
            }

            leitor.close();

        } catch (IOException erro) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar arquivo!");
        }
    }

    // Método principal que inicia o programa
    public static void main(String[] args) {
        new SistemaControleEstoque().setVisible(true);
    }
}