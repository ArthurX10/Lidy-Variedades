package org.example.lidyvariedadesdesktop.viewmodel;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.lidyvariedadesdesktop.Categoria;
import org.example.lidyvariedadesdesktop.Marca;
import org.example.lidyvariedadesdesktop.Produto;
import org.example.lidyvariedadesdesktop.service.ProdutoService;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * ViewModel para gerenciamento de produtos e estoque.
 * Centraliza estado e lógica de produto, separando da camada de apresentação.
 */
public class EstoqueViewModel {

    private final ProdutoService produtoService = new ProdutoService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();
    private final ObservableList<Marca> marcas = FXCollections.observableArrayList();
    private final ObservableList<Categoria> categorias = FXCollections.observableArrayList();

    public ObservableList<Produto> getProdutos() {
        return produtos;
    }

    public ObservableList<Marca> getMarcas() {
        return marcas;
    }

    public ObservableList<Categoria> getCategorias() {
        return categorias;
    }

    /** Carrega todos os produtos do backend */
    public void carregarProdutos(Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                List<Produto> result = produtoService.listarTodos();
                Platform.runLater(() -> {
                    produtos.setAll(result);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Pesquisa produtos por nome */
    public void pesquisar(String termo, Runnable onSuccess, Consumer<String> onError) {
        if (termo == null || termo.trim().isEmpty()) {
            carregarProdutos(onSuccess, onError);
            return;
        }
        executor.submit(() -> {
            try {
                List<Produto> result = produtoService.buscarPorNome(termo.trim());
                Platform.runLater(() -> {
                    produtos.setAll(result);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Carrega marcas e categorias para os combos */
    public void carregarReferencias(Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                List<Marca> m = produtoService.listarMarcas();
                List<Categoria> c = produtoService.listarCategorias();
                Platform.runLater(() -> {
                    marcas.setAll(m);
                    categorias.setAll(c);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Cria um objeto Produto a partir dos dados do formulário */
    public Produto criarProduto(String nome, String codigo, Marca marca, Categoria categoria,
                                BigDecimal precoCusto, BigDecimal precoVenda,
                                int estoque, int estoqueMinimo) {
        Produto p = new Produto();
        p.setNome(nome);
        p.setCodigoReferencia(codigo);
        p.setMarca(marca);
        p.setCategoria(categoria);
        p.setPrecoCusto(precoCusto);
        p.setPrecoVenda(precoVenda);
        p.setQuantidadeEstoque(estoque);
        p.setEstoqueMinimo(estoqueMinimo);
        return p;
    }

    /** Salva (cadastra) um novo produto */
    public void cadastrarProduto(Produto produto, Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                produtoService.cadastrar(produto);
                Platform.runLater(onSuccess);
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Atualiza um produto existente */
    public void atualizarProduto(Produto produto, Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                produtoService.atualizar(produto.getId(), produto);
                Platform.runLater(onSuccess);
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Exclui um produto */
    public void excluirProduto(Long id, Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                produtoService.excluir(id);
                Platform.runLater(onSuccess);
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}