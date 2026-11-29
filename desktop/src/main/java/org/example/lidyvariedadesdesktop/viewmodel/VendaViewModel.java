package org.example.lidyvariedadesdesktop.viewmodel;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.lidyvariedadesdesktop.Cliente;
import org.example.lidyvariedadesdesktop.ItemCarrinho;
import org.example.lidyvariedadesdesktop.ItemVendaRequest;
import org.example.lidyvariedadesdesktop.Produto;
import org.example.lidyvariedadesdesktop.Venda;
import org.example.lidyvariedadesdesktop.VendaRequest;
import org.example.lidyvariedadesdesktop.service.ClienteService;
import org.example.lidyvariedadesdesktop.service.VendaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * ViewModel para vendas (PDV) e histórico de vendas.
 * Centraliza estado e lógica, separando da camada de apresentação.
 */
public class VendaViewModel {

    private final ClienteService clienteService = new ClienteService();
    private final VendaService vendaService = new VendaService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private final ObservableList<Venda> vendas = FXCollections.observableArrayList();

    public ObservableList<Cliente> getClientes() {
        return clientes;
    }

    public ObservableList<Venda> getVendas() {
        return vendas;
    }

    // ==== CLIENTES ====

    /** Carrega todos os clientes */
    public void carregarClientes(Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                List<Cliente> result = clienteService.listarTodos();
                Platform.runLater(() -> {
                    clientes.setAll(result);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Pesquisa clientes por nome */
    public void pesquisarCliente(String termo, Runnable onSuccess, Consumer<String> onError) {
        if (termo == null || termo.trim().isEmpty()) {
            carregarClientes(onSuccess, onError);
            return;
        }
        executor.submit(() -> {
            try {
                List<Cliente> result = clienteService.buscar(termo.trim());
                Platform.runLater(() -> {
                    clientes.setAll(result);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Cria um novo cliente */
    public Cliente criarCliente(String nome, String telefone, String endereco) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setTelefone(telefone);
        c.setEndereco(endereco);
        return c;
    }

    /** Salva um cliente */
    public void salvarCliente(Cliente cliente, Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                clienteService.cadastrar(cliente);
                Platform.runLater(onSuccess);
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Exclui um cliente */
    public void excluirCliente(Long id, Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                clienteService.excluir(id);
                Platform.runLater(onSuccess);
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    // ==== HISTÓRICO DE VENDAS ====

    /** Carrega todas as vendas */
    public void carregarVendas(Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                List<Venda> result = vendaService.listarTodas();
                Platform.runLater(() -> {
                    vendas.setAll(result);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    /** Filtra vendas por período */
    public void filtrarVendas(LocalDate inicio, LocalDate fim, Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                List<Venda> todas = vendaService.listarTodas();
                List<Venda> filtradas = new ArrayList<>();

                for (Venda v : todas) {
                    if (v.getDataVenda() == null) continue;
                    LocalDate dataVenda = v.getDataVenda().toLocalDate();

                    boolean aposInicio = (inicio == null) || !dataVenda.isBefore(inicio);
                    boolean antesFim = (fim == null) || !dataVenda.isAfter(fim);

                    if (aposInicio && antesFim) {
                        filtradas.add(v);
                    }
                }

                Platform.runLater(() -> {
                    vendas.setAll(filtradas);
                    onSuccess.run();
                });
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept(e.getMessage()));
            }
        });
    }

    // ==== PDV (CARRINHO) ====

    /**
     * Adiciona um item ao carrinho. Se o produto já existe, soma a quantidade.
     * @return true se adicionou com sucesso, false se estoque insuficiente
     */
    public boolean adicionarItem(ObservableList<ItemCarrinho> carrinho, Produto produto, int quantidade) {
        if (produto.getQuantidadeEstoque() < quantidade) {
            return false;
        }

        // Se o produto já estiver no carrinho, apenas soma a quantidade
        for (ItemCarrinho item : carrinho) {
            if (item.getProduto() != null && item.getProduto().getId().equals(produto.getId())) {
                int novaQtd = item.getQuantidade() + quantidade;
                if (produto.getQuantidadeEstoque() < novaQtd) {
                    return false;
                }
                item.setQuantidade(novaQtd);
                item.setSubtotal(item.getPrecoUnitario().multiply(BigDecimal.valueOf(novaQtd)));
                return true;
            }
        }

        carrinho.add(new ItemCarrinho(produto, quantidade));
        return true;
    }

    /** Calcula o total do carrinho */
    public BigDecimal calcularTotal(ObservableList<ItemCarrinho> carrinho) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho item : carrinho) {
            if (item.getSubtotal() != null) {
                total = total.add(item.getSubtotal());
            }
        }
        return total;
    }

    /** Finaliza uma venda no backend */
    public void finalizarVenda(Cliente cliente, String formaPagamento,
                               ObservableList<ItemCarrinho> carrinho,
                               Runnable onSuccess, Consumer<String> onError) {
        executor.submit(() -> {
            try {
                VendaRequest request = new VendaRequest();
                if (cliente != null) {
                    request.setClienteId(cliente.getId());
                }
                request.setFormaPagamento(formaPagamento);

                List<ItemVendaRequest> itens = new ArrayList<>();
                for (ItemCarrinho item : carrinho) {
                    ItemVendaRequest itemReq = new ItemVendaRequest();
                    itemReq.setProdutoId(item.getProduto().getId());
                    itemReq.setQuantidade(item.getQuantidade());
                    itens.add(itemReq);
                }
                request.setItens(itens);

                vendaService.finalizarVenda(request);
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