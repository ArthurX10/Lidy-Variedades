package org.example.lidyvariedadesdesktop;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.lidyvariedadesdesktop.controller.ClienteController;
import org.example.lidyvariedadesdesktop.controller.ProdutoController;
import org.example.lidyvariedadesdesktop.controller.VendaController;
import org.example.lidyvariedadesdesktop.controller.VendaHistoricoController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controller principal (Shell) - refatorado de 794 linhas.
 * Coordena os sub-controllers e compartilha dados entre eles.
 * 
 * Os controllers dos tabs são instanciados pelo FXMLLoader através dos
 * arquivos FXML incluídos. Este controller serve como orquestrador.
 */
public class HelloController {

    @FXML private Label lblStatus;
    @FXML private Label lblConexao;

    // Referências aos nós raiz dos tabs (VBox criados pelo fx:include)
    // Cada nó tem seu próprio controller definido no fx:controller do FXML incluído
    @FXML private VBox produtosTab;
    @FXML private VBox clientesTab;
    @FXML private VBox vendaTab;
    @FXML private VBox vendaHistoricoTab;

    // Controllers dos tabs - obtidos via findLoadingController do FXMLLoader
    private ProdutoController produtoController;
    private ClienteController clienteController;
    private VendaController vendaController;
    private VendaHistoricoController vendaHistoricoController;

    // Shared executor for background tasks
    private ExecutorService executor;

    @FXML
    public void initialize() {
        // Inicializa o executor
        executor = Executors.newSingleThreadExecutor();
    }

    /**
     * Método chamado pelo HelloApplication após o carregamento do FXML
     * para injetar os controllers manualmente.
     */
    public void setControllers(ProdutoController produtoController,
                               ClienteController clienteController,
                               VendaController vendaController,
                               VendaHistoricoController vendaHistoricoController) {
        this.produtoController = produtoController;
        this.clienteController = clienteController;
        this.vendaController = vendaController;
        this.vendaHistoricoController = vendaHistoricoController;

        // Compartilha dados: PDV precisa das listas de produtos e clientes
        if (vendaController != null) {
            vendaController.setDados(
                clienteController != null ? clienteController.getClientes() : null,
                produtoController != null ? produtoController.getProdutos() : null
            );
        }

        // VendaHistorico usa o mesmo ViewModel que ClienteController
        if (clienteController != null && vendaHistoricoController != null) {
            vendaHistoricoController.setViewModel(clienteController.getViewModel());
        }
    }

    // ==== Métodos delegados para onAction no root FXML (se houver botões no header) ====
    
    @FXML
    public void onCarregarProdutos() {
        if (produtoController != null) produtoController.onCarregarProdutos();
    }

    @FXML
    public void onPesquisar() {
        if (produtoController != null) produtoController.onPesquisar();
    }

    @FXML
    public void onLimparPesquisa() {
        if (produtoController != null) produtoController.onLimparPesquisa();
    }

    @FXML
    public void onCarregarClientes() {
        if (clienteController != null) clienteController.onCarregarClientes();
    }

    @FXML
    public void onPesquisarCliente() {
        if (clienteController != null) clienteController.onPesquisarCliente();
    }

    @FXML
    public void onLimparPesquisaCliente() {
        if (clienteController != null) clienteController.onLimparPesquisaCliente();
    }

    @FXML
    public void onRecarregarVendas() {
        if (vendaHistoricoController != null) vendaHistoricoController.onRecarregarVendas();
    }

    @FXML
    public void onFiltrarVendas() {
        if (vendaHistoricoController != null) vendaHistoricoController.onFiltrarVendas();
    }

    public void cleanup() {
        if (executor != null) executor.shutdown();
        if (produtoController != null) produtoController.cleanup();
        if (vendaController != null) vendaController.cleanup();
        if (vendaHistoricoController != null) vendaHistoricoController.cleanup();
    }
}