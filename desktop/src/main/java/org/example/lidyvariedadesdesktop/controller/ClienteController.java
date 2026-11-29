package org.example.lidyvariedadesdesktop.controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.lidyvariedadesdesktop.Cliente;
import org.example.lidyvariedadesdesktop.viewmodel.VendaViewModel;

import java.util.Optional;

/**
 * Controller para aba de Clientes.
 * Parte da refatoração do HelloController (antes: 794 linhas -> agora modularizado).
 */
public class ClienteController {

    @FXML private TableView<Cliente> tabelaClientes;
    @FXML private TableColumn<Cliente, Long> colClienteId;
    @FXML private TableColumn<Cliente, String> colClienteNome;
    @FXML private TableColumn<Cliente, String> colClienteTelefone;
    @FXML private TableColumn<Cliente, String> colClienteEndereco;
    @FXML private TextField txtPesquisaCliente;
    @FXML private Label lblStatus;

    private VendaViewModel viewModel;

    /** Permite ao HelloController compartilhar a lista de clientes (para o PDV) */
    public ObservableList<Cliente> getClientes() {
        return viewModel.getClientes();
    }

    public void setViewModel(VendaViewModel viewModel) {
        this.viewModel = viewModel;
    }

    public VendaViewModel getViewModel() {
        return viewModel;
    }

    @FXML
    public void initialize() {
        if (viewModel == null) {
            viewModel = new VendaViewModel();
        }
        mapearColunas();
        onCarregarClientes();
    }

    private void mapearColunas() {
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClienteNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colClienteTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colClienteEndereco.setCellValueFactory(new PropertyValueFactory<>("endereco"));
        tabelaClientes.setItems(viewModel.getClientes());
    }

    @FXML
    public void onCarregarClientes() {
        lblStatus.setText("Atualizando lista de clientes...");
        viewModel.carregarClientes(() ->
            lblStatus.setText("Total de clientes: " + viewModel.getClientes().size()),
            erro -> lblStatus.setText("Erro ao carregar clientes: " + erro));
    }

    @FXML
    public void onPesquisarCliente() {
        String termo = txtPesquisaCliente.getText();
        if (termo == null || termo.trim().isEmpty()) {
            onCarregarClientes();
            return;
        }

        lblStatus.setText("Buscando clientes por: '" + termo + "'...");
        viewModel.pesquisarCliente(termo, () ->
            lblStatus.setText("Encontrados: " + viewModel.getClientes().size() + " cliente(s)"),
            erro -> lblStatus.setText("Erro na busca de clientes: " + erro));
    }

    @FXML
    public void onLimparPesquisaCliente() {
        txtPesquisaCliente.clear();
        onCarregarClientes();
    }

    @FXML
    public void onNovoCliente() {
        Dialog<Cliente> dialog = criarDialogNovoCliente();
        Optional<Cliente> result = dialog.showAndWait();
        result.ifPresent(cliente -> {
            lblStatus.setText("Salvando cliente...");
            viewModel.salvarCliente(cliente, this::onCarregarClientes,
                erro -> mostrarAlerta("Erro ao salvar cliente: " + erro));
        });
    }

    private Dialog<Cliente> criarDialogNovoCliente() {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle("Cadastrar Novo Cliente");
        dialog.setHeaderText("Preencha os dados do cliente:");

        ButtonType salvarBtnType = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(salvarBtnType, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField txtNome = new TextField();
        txtNome.setPromptText("Ex: Maria da Silva");

        TextField txtTelefone = new TextField();
        txtTelefone.setPromptText("Ex: (84) 99999-9999");

        TextField txtEndereco = new TextField();
        txtEndereco.setPromptText("Ex: Rua das Flores, 123");

        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label("Telefone:"), 0, 1);
        grid.add(txtTelefone, 1, 1);
        grid.add(new Label("Endereço:"), 0, 2);
        grid.add(txtEndereco, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == salvarBtnType) {
                if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
                    return null;
                }
                return viewModel.criarCliente(
                    txtNome.getText().trim(),
                    txtTelefone.getText().trim(),
                    txtEndereco.getText().trim());
            }
            return null;
        });

        return dialog;
    }

    @FXML
    public void onExcluirCliente() {
        Cliente selecionado = tabelaClientes.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Por favor, selecione um cliente na tabela.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir o cliente '" + selecionado.getNome() + "'?");
        confirm.setTitle("Confirmar Exclusão");
        Optional<ButtonType> resposta = confirm.showAndWait();

        if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
            lblStatus.setText("Excluindo cliente...");
            viewModel.excluirCliente(selecionado.getId(), this::onCarregarClientes,
                erro -> mostrarAlerta("Erro ao excluir cliente: " + erro));
        }
    }

    private void mostrarAlerta(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING, mensagem);
        alert.show();
    }
}