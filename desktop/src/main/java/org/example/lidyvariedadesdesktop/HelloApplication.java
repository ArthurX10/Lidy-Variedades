package org.example.lidyvariedadesdesktop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.example.lidyvariedadesdesktop.controller.ClienteController;
import org.example.lidyvariedadesdesktop.controller.ProdutoController;
import org.example.lidyvariedadesdesktop.controller.VendaController;
import org.example.lidyvariedadesdesktop.controller.VendaHistoricoController;

import java.io.IOException;

public class HelloApplication extends Application {

    private HelloController mainController;

    @Override
    public void start(Stage stage) throws IOException {
        // Carrega o FXML principal
        FXMLLoader mainLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        BorderPane root = mainLoader.load();
        mainController = mainLoader.getController();

        // Carrega os tabs e seus controllers manualmente
        loadTabs(root);

        // Aplica folha de estilo moderna
        if (HelloApplication.class.getResource("style.css") != null) {
            Scene scene = new Scene(root, 980, 620);
            scene.getStylesheets().add(HelloApplication.class.getResource("style.css").toExternalForm());
            
            stage.setTitle("Lidy Variedades - Sistema de Gestão");
            stage.setScene(scene);
            stage.setMinWidth(800);
            stage.setMinHeight(500);
            stage.show();
        }
    }

    /**
     * Carrega os controllers dos tabs manualmente.
     */
    private void loadTabs(BorderPane root) throws IOException {
        // Carrega ProdutoController
        FXMLLoader produtosLoader = new FXMLLoader(
            HelloApplication.class.getResource("produtos-view.fxml")
        );
        javafx.scene.Node produtosContent = produtosLoader.load();
        ProdutoController produtosController = produtosLoader.getController();
        
        // Carrega ClienteController
        FXMLLoader clientesLoader = new FXMLLoader(
            HelloApplication.class.getResource("clientes-view.fxml")
        );
        javafx.scene.Node clientesContent = clientesLoader.load();
        ClienteController clientesController = clientesLoader.getController();
        
        // Carrega VendaController
        FXMLLoader vendaLoader = new FXMLLoader(
            HelloApplication.class.getResource("venda-view.fxml")
        );
        javafx.scene.Node vendaContent = vendaLoader.load();
        VendaController vendaController = vendaLoader.getController();
        
        // Carrega VendaHistoricoController
        FXMLLoader historicoLoader = new FXMLLoader(
            HelloApplication.class.getResource("venda-historico-view.fxml")
        );
        javafx.scene.Node historicoContent = historicoLoader.load();
        VendaHistoricoController historicoController = historicoLoader.getController();

        // Injeta os controllers no controller principal
        mainController.setControllers(
            produtosController,
            clientesController,
            vendaController,
            historicoController
        );

        // Cria o TabPane com os tabs
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // Tab de Produtos
        Tab produtosTab = new Tab("📦 Produtos", produtosContent);
        produtosTab.setClosable(false);
        
        // Tab de Clientes
        Tab clientesTab = new Tab("👥 Clientes", clientesContent);
        clientesTab.setClosable(false);
        
        // Tab de Venda
        Tab vendaTab = new Tab("🛒 Realizar Venda", vendaContent);
        vendaTab.setClosable(false);
        
        // Tab de Histórico
        Tab historicoTab = new Tab("📊 Histórico de Vendas", historicoContent);
        historicoTab.setClosable(false);
        
        tabPane.getTabs().addAll(produtosTab, clientesTab, vendaTab, historicoTab);
        
        // Substitui o centro do BorderPane
        root.setCenter(tabPane);
    }

    @Override
    public void stop() {
        // Cleanup: shutdown dos ViewModels
        if (mainController != null) {
            mainController.cleanup();
        }
    }
}