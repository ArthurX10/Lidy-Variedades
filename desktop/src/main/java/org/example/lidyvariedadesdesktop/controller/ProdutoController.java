package org.example.lidyvariedadesdesktop.controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.lidyvariedadesdesktop.Categoria;
import org.example.lidyvariedadesdesktop.Marca;
import org.example.lidyvariedadesdesktop.Produto;
import org.example.lidyvariedadesdesktop.viewmodel.EstoqueViewModel;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Controller para aba de Produtos/Estoque.
 * Parte da refatoração do HelloController (antes: 794 linhas -> agora modularizado).
 */
public class ProdutoController {

    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, Long> colId;
    @FXML private TableColumn<Produto, String> colCodigo;
    @FXML private TableColumn<Produto, String> colNome;
    @FXML private TableColumn<Produto, String> colCategoria;
    @FXML private TableColumn<Produto, String> colMarca;
    @FXML private TableColumn<Produto, BigDecimal> colPrecoCusto;
    @FXML private TableColumn<Produto, BigDecimal> colPrecoVenda;
    @FXML private TableColumn<Produto, Integer> colEstoque;
    @FXML private TableColumn<Produto, Integer> colEstoqueMinimo;

    @FXML private TextField txtPesquisa;
    @FXML private Label lblStatus;
    @FXML private Label lblConexao;

    private final EstoqueViewModel viewModel = new EstoqueViewModel();

    /** Permite ao HelloController compartilhar a lista de produtos (para o PDV) */
    public ObservableList<Produto> getProdutos() {
        return viewModel.getProdutos();
    }

    public EstoqueViewModel getViewModel() {
        return viewModel;
    }

    @FXML
    public void initialize() {
        mapearColunas();
        onCarregarProdutos();
        viewModel.carregarReferencias(() -> {}, this::mostrarErro);
    }

    private void mapearColunas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoReferencia"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoriaNome"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marcaNome"));
        colPrecoCusto.setCellValueFactory(new PropertyValueFactory<>("precoCusto"));
        colPrecoVenda.setCellValueFactory(new PropertyValueFactory<>("precoVenda"));
        colEstoque.setCellValueFactory(new PropertyValueFactory<>("quantidadeEstoque"));
        colEstoqueMinimo.setCellValueFactory(new PropertyValueFactory<>("estoqueMinimo"));
        tabelaProdutos.setItems(viewModel.getProdutos());
    }

    @FXML
    public void onCarregarProdutos() {
        lblStatus.setText("Atualizando lista de produtos...");
        viewModel.carregarProdutos(() -> {
            atualizarConexao(true);
            lblStatus.setText("Total de produtos cadastrados: " + viewModel.getProdutos().size());
        }, erro -> {
            atualizarConexao(false);
            lblStatus.setText("Erro ao conectar à API: " + erro);
        });
    }

    @FXML
    public void onPesquisar() {
        String termo = txtPesquisa.getText();
        if (termo == null || termo.trim().isEmpty()) {
            onCarregarProdutos();
            return;
        }

        lblStatus.setText("Filtrando produtos por: '" + termo + "'...");
        viewModel.pesquisar(termo, () ->
            lblStatus.setText("Encontrados: " + viewModel.getProdutos().size() + " produto(s)"),
            erro -> lblStatus.setText("Erro na busca: " + erro));
    }

    @FXML
    public void onLimparPesquisa() {
        txtPesquisa.clear();
        onCarregarProdutos();
    }

    @FXML
    public void onNovoProduto() {
        Dialog<Produto> dialog = criarDialogNovoProduto();
        Optional<Produto> result = dialog.showAndWait();

        result.ifPresent(produto -> {
            // Verifica se produto com mesmo nome ou referência já existe
            Optional<Produto> existente = viewModel.getProdutos().stream()
                .filter(p -> (p.getNome() != null && produto.getNome() != null
                              && p.getNome().trim().equalsIgnoreCase(produto.getNome().trim()))
                          || (p.getCodigoReferencia() != null && !p.getCodigoReferencia().trim().isEmpty()
                              && produto.getCodigoReferencia() != null
                              && p.getCodigoReferencia().trim().equalsIgnoreCase(produto.getCodigoReferencia().trim())))
                .findFirst();

            if (existente.isPresent()) {
                tratarDuplicata(existente.get(), produto);
            } else {
                lblStatus.setText("Salvando produto...");
                viewModel.cadastrarProduto(produto, this::onCarregarProdutos,
                    erro -> mostrarAlerta("Erro ao salvar: " + erro));
            }
        });
    }

    private Dialog<Produto> criarDialogNovoProduto() {
        Dialog<Produto> dialog = new Dialog<>();
        dialog.setTitle("Cadastrar Novo Produto");
        dialog.setHeaderText("Preencha os dados do novo produto:");

        ButtonType salvarBtnType = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(salvarBtnType, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField txtNome = new TextField();
        txtNome.setPromptText("Ex: Blusa Estampada");

        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("Ex: REF-001");

        ComboBox<Marca> comboMarca = new ComboBox<>();
        comboMarca.setPromptText("Selecione a Marca");
        comboMarca.setPrefWidth(220);
        comboMarca.setItems(viewModel.getMarcas());
        if (!viewModel.getMarcas().isEmpty()) {
            comboMarca.setValue(viewModel.getMarcas().get(0));
        }

        ComboBox<Categoria> comboCategoria = new ComboBox<>();
        comboCategoria.setPromptText("Selecione a Categoria");
        comboCategoria.setPrefWidth(220);
        comboCategoria.setItems(viewModel.getCategorias());
        if (!viewModel.getCategorias().isEmpty()) {
            comboCategoria.setValue(viewModel.getCategorias().get(0));
        }

        TextField txtPrecoCusto = new TextField("0.00");
        TextField txtPrecoVenda = new TextField("0.00");
        TextField txtEstoque = new TextField("0");
        TextField txtEstoqueMin = new TextField("0");

        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label("Cód. Referência:"), 0, 1);
        grid.add(txtCodigo, 1, 1);
        grid.add(new Label("Marca:"), 0, 2);
        grid.add(comboMarca, 1, 2);
        grid.add(new Label("Categoria:"), 0, 3);
        grid.add(comboCategoria, 1, 3);
        grid.add(new Label("Preço de Custo:"), 0, 4);
        grid.add(txtPrecoCusto, 1, 4);
        grid.add(new Label("Preço de Venda:"), 0, 5);
        grid.add(txtPrecoVenda, 1, 5);
        grid.add(new Label("Estoque Atual:"), 0, 6);
        grid.add(txtEstoque, 1, 6);
        grid.add(new Label("Estoque Mínimo:"), 0, 7);
        grid.add(txtEstoqueMin, 1, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == salvarBtnType) {
                Produto p = new Produto();
                p.setNome(txtNome.getText());
                p.setCodigoReferencia(txtCodigo.getText());
                p.setMarca(comboMarca.getValue());
                p.setCategoria(comboCategoria.getValue());
                try {
                    p.setPrecoCusto(new BigDecimal(txtPrecoCusto.getText().replace(",", ".")));
                    p.setPrecoVenda(new BigDecimal(txtPrecoVenda.getText().replace(",", ".")));
                    p.setQuantidadeEstoque(Integer.parseInt(txtEstoque.getText().trim()));
                    p.setEstoqueMinimo(Integer.parseInt(txtEstoqueMin.getText().trim()));
                } catch (Exception ex) {
                    // Mantém valores default se conversão falhar
                }
                return p;
            }
            return null;
        });

        return dialog;
    }

    private void tratarDuplicata(Produto prodExistente, Produto produto) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "O produto '" + prodExistente.getNome() + "' já está cadastrado!\n" +
            "Estoque atual: " + prodExistente.getQuantidadeEstoque() + " unidades.\n\n" +
            "Deseja apenas ADICIONAR " + produto.getQuantidadeEstoque() + " unidades ao estoque existente?",
            ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
        confirm.setTitle("Produto Já Cadastrado");
        confirm.setHeaderText("Produto existente encontrado");
        Optional<ButtonType> resp = confirm.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.YES) {
            prodExistente.setQuantidadeEstoque(prodExistente.getQuantidadeEstoque() + produto.getQuantidadeEstoque());
            if (produto.getPrecoVenda() != null && produto.getPrecoVenda().compareTo(BigDecimal.ZERO) > 0) {
                prodExistente.setPrecoVenda(produto.getPrecoVenda());
            }
            if (produto.getPrecoCusto() != null && produto.getPrecoCusto().compareTo(BigDecimal.ZERO) > 0) {
                prodExistente.setPrecoCusto(produto.getPrecoCusto());
            }
            lblStatus.setText("Atualizando estoque...");
            viewModel.atualizarProduto(prodExistente, this::onCarregarProdutos,
                erro -> mostrarAlerta("Erro ao atualizar estoque: " + erro));
        }
        // NO ou CANCEL: não faz nada
    }

    @FXML
    public void onAdicionarEstoque() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Por favor, selecione um produto na tabela para adicionar estoque.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Repor Estoque");
        dialog.setHeaderText("Produto: " + selecionado.getNome() + "\nEstoque atual: " + selecionado.getQuantidadeEstoque() + " unidades");
        dialog.setContentText("Quantidade a ADICIONAR:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(qtdStr -> {
            try {
                int qtdAdicionar = Integer.parseInt(qtdStr.trim());
                if (qtdAdicionar <= 0) {
                    mostrarAlerta("A quantidade deve ser maior que zero.");
                    return;
                }

                selecionado.setQuantidadeEstoque(selecionado.getQuantidadeEstoque() + qtdAdicionar);
                lblStatus.setText("Atualizando estoque...");
                viewModel.atualizarProduto(selecionado, () -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION,
                        "Estoque atualizado com sucesso!\nNovo total: " + selecionado.getQuantidadeEstoque() + " unidades.");
                    alert.setTitle("Estoque Atualizado");
                    alert.setHeaderText("Sucesso");
                    alert.show();
                    onCarregarProdutos();
                }, erro -> mostrarAlerta("Erro ao atualizar estoque: " + erro));

            } catch (NumberFormatException e) {
                mostrarAlerta("Por favor, digite um número inteiro válido.");
            }
        });
    }

    @FXML
    public void onExcluirProduto() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Por favor, selecione um produto na tabela.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir '" + selecionado.getNome() + "'?");
        confirm.setTitle("Confirmar Exclusão");
        Optional<ButtonType> resposta = confirm.showAndWait();

        if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
            viewModel.excluirProduto(selecionado.getId(), this::onCarregarProdutos,
                erro -> mostrarAlerta("Erro ao excluir: " + erro));
        }
    }

    private void atualizarConexao(boolean conectado) {
        if (lblConexao != null) {
            if (conectado) {
                lblConexao.setText("● Conectado à API");
                lblConexao.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
            } else {
                lblConexao.setText("○ Desconectado");
                lblConexao.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            }
        }
    }

    private void mostrarErro(String mensagem) {
        lblStatus.setText("Erro: " + mensagem);
    }

    private void mostrarAlerta(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING, mensagem);
        alert.show();
    }

    public void cleanup() {
        viewModel.shutdown();
    }
}