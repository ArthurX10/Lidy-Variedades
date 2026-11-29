package org.example.lidyvariedadesdesktop.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.lidyvariedadesdesktop.Cliente;
import org.example.lidyvariedadesdesktop.ItemCarrinho;
import org.example.lidyvariedadesdesktop.ItemVendaRequest;
import org.example.lidyvariedadesdesktop.Produto;
import org.example.lidyvariedadesdesktop.VendaRequest;
import org.example.lidyvariedadesdesktop.viewmodel.VendaViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller para aba de Vendas (PDV - Ponto de Venda).
 * Parte da refatoração do HelloController (antes: 794 linhas -> agora modularizado).
 */
public class VendaController {

    @FXML private ComboBox<Cliente> comboClienteVenda;
    @FXML private ComboBox<Produto> comboProdutoVenda;
    @FXML private Label lblEstoqueDisponivel;
    @FXML private TextField txtQtdItem;
    @FXML private TableView<ItemCarrinho> tabelaCarrinho;
    @FXML private TableColumn<ItemCarrinho, String> colCarrinhoProduto;
    @FXML private TableColumn<ItemCarrinho, Integer> colCarrinhoQtd;
    @FXML private TableColumn<ItemCarrinho, BigDecimal> colCarrinhoPreco;
    @FXML private TableColumn<ItemCarrinho, BigDecimal> colCarrinhoSubtotal;
    @FXML private ComboBox<String> comboFormaPagamento;
    @FXML private Label lblTotalVenda;

    private VendaViewModel viewModel;
    private final ObservableList<ItemCarrinho> listaCarrinho = FXCollections.observableArrayList();

    public VendaController() {
        this.viewModel = new VendaViewModel();
    }

    /** Permite ao HelloController injetar as listas compartilhadas de clientes/produtos */
    public void setDados(ObservableList<Cliente> clientes, ObservableList<Produto> produtos) {
        comboClienteVenda.setItems(clientes);
        comboProdutoVenda.setItems(produtos);
    }

    @FXML
    public void initialize() {
        // Mapeia colunas do carrinho
        colCarrinhoProduto.setCellValueFactory(new PropertyValueFactory<>("produtoNome"));
        colCarrinhoQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colCarrinhoPreco.setCellValueFactory(new PropertyValueFactory<>("precoUnitario"));
        colCarrinhoSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tabelaCarrinho.setItems(listaCarrinho);

        // Formas de pagamento
        comboFormaPagamento.getItems().addAll("Dinheiro", "PIX", "Cartão de Débito", "Cartão de Crédito");
        comboFormaPagamento.setValue("Dinheiro");

        // Atualiza label de estoque quando seleciona um produto no caixa
        comboProdutoVenda.setOnAction(e -> atualizarEstoqueDisponivel());

        if (txtQtdItem.getText() == null || txtQtdItem.getText().isEmpty()) {
            txtQtdItem.setText("1");
        }
    }

    private void atualizarEstoqueDisponivel() {
        Produto p = comboProdutoVenda.getValue();
        if (p != null) {
            lblEstoqueDisponivel.setText("Estoque: " + p.getQuantidadeEstoque());
        } else {
            lblEstoqueDisponivel.setText("Estoque: -");
        }
    }

    @FXML
    public void onAdicionarItemCarrinho() {
        Produto produto = comboProdutoVenda.getValue();
        if (produto == null) {
            mostrarAlerta("Por favor, selecione um produto para adicionar.");
            return;
        }

        int qtd;
        try {
            qtd = Integer.parseInt(txtQtdItem.getText().trim());
            if (qtd <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("A quantidade deve ser um número inteiro positivo.");
            return;
        }

        boolean ok = viewModel.adicionarItem(listaCarrinho, produto, qtd);
        if (!ok) {
            mostrarAlerta("Estoque insuficiente! Disponível: " + produto.getQuantidadeEstoque());
            return;
        }

        tabelaCarrinho.refresh();
        atualizarTotalVenda();
        txtQtdItem.setText("1");
    }

    @FXML
    public void onRemoverItemCarrinho() {
        ItemCarrinho selecionado = tabelaCarrinho.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Por favor, selecione um item no carrinho para remover.");
            return;
        }
        listaCarrinho.remove(selecionado);
        atualizarTotalVenda();
    }

    @FXML
    public void onLimparCarrinho() {
        listaCarrinho.clear();
        atualizarTotalVenda();
    }

    private void atualizarTotalVenda() {
        BigDecimal total = viewModel.calcularTotal(listaCarrinho);
        lblTotalVenda.setText(String.format("TOTAL: R$ %.2f", total));
    }

    @FXML
    public void onFinalizarVenda() {
        if (listaCarrinho.isEmpty()) {
            mostrarAlerta("O carrinho está vazio! Adicione ao menos um produto.");
            return;
        }

        String formaPagamento = comboFormaPagamento.getValue();
        if (formaPagamento == null || formaPagamento.trim().isEmpty()) {
            mostrarAlerta("Selecione a forma de pagamento.");
            return;
        }

        Cliente cliente = comboClienteVenda.getValue();
        lblTotalVenda.setText("Finalizando venda...");

        viewModel.finalizarVenda(cliente, formaPagamento, listaCarrinho, () -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Venda realizada com sucesso!");
            alert.setTitle("Sucesso");
            alert.setHeaderText("Venda Finalizada");
            alert.show();

            onLimparCarrinho();
            comboClienteVenda.setValue(null);
            comboProdutoVenda.setValue(null);
            lblEstoqueDisponivel.setText("Estoque: -");
        }, mensagemErro -> {
            mostrarAlerta("Erro ao finalizar venda: " + mensagemErro);
            lblTotalVenda.setText("Erro na venda");
        });
    }

    private void mostrarAlerta(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING, mensagem);
        alert.show();
    }

    public void cleanup() {
        viewModel.shutdown();
    }
}