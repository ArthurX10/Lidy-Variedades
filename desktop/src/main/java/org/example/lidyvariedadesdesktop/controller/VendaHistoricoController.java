package org.example.lidyvariedadesdesktop.controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.lidyvariedadesdesktop.Venda;
import org.example.lidyvariedadesdesktop.viewmodel.VendaViewModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller para aba de Histórico de Vendas (Relatório).
 * Parte da refatoração do HelloController (antes: 794 linhas -> agora modularizado).
 */
public class VendaHistoricoController {

    @FXML private DatePicker dateInicio;
    @FXML private DatePicker dateFim;
    @FXML private TableView<Venda> tabelaVendas;
    @FXML private TableColumn<Venda, Long> colVendaId;
    @FXML private TableColumn<Venda, String> colVendaData;
    @FXML private TableColumn<Venda, String> colVendaCliente;
    @FXML private TableColumn<Venda, String> colVendaPagamento;
    @FXML private TableColumn<Venda, BigDecimal> colVendaTotal;
    @FXML private TableColumn<Venda, BigDecimal> colVendaLucro;
    @FXML private Label lblTotalVendas;
    @FXML private Label lblTotalLucro;
    @FXML private Label lblStatus;

    private VendaViewModel viewModel;

    public VendaHistoricoController() {
        this.viewModel = new VendaViewModel();
    }

    public void setViewModel(VendaViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @FXML
    public void initialize() {
        colVendaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colVendaData.setCellValueFactory(new PropertyValueFactory<>("dataFormatada"));
        colVendaCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNome"));
        colVendaPagamento.setCellValueFactory(new PropertyValueFactory<>("formaPagamento"));
        colVendaTotal.setCellValueFactory(new PropertyValueFactory<>("totalVenda"));
        colVendaLucro.setCellValueFactory(new PropertyValueFactory<>("lucro"));
        tabelaVendas.setItems(viewModel.getVendas());

        viewModel.carregarVendas(this::atualizarResumo, this::mostrarErro);
    }

    @FXML
    public void onRecarregarVendas() {
        lblStatus.setText("Atualizando histórico de vendas...");
        viewModel.carregarVendas(() -> {
            atualizarResumo();
            lblStatus.setText("Total de vendas registradas: " + viewModel.getVendas().size());
        }, this::mostrarErro);
    }

    @FXML
    public void onFiltrarVendas() {
        LocalDate inicio = dateInicio != null ? dateInicio.getValue() : null;
        LocalDate fim = dateFim != null ? dateFim.getValue() : null;

        lblStatus.setText("Filtrando vendas...");
        viewModel.filtrarVendas(inicio, fim, () -> {
            atualizarResumo();
            lblStatus.setText("Vendas no período: " + viewModel.getVendas().size());
        }, this::mostrarErro);
    }

    private void atualizarResumo() {
        BigDecimal totalVendido = BigDecimal.ZERO;
        BigDecimal totalLucro = BigDecimal.ZERO;

        for (Venda v : viewModel.getVendas()) {
            if (v.getTotalVenda() != null) {
                totalVendido = totalVendido.add(v.getTotalVenda());
            }
            if (v.getLucro() != null) {
                totalLucro = totalLucro.add(v.getLucro());
            }
        }

        if (lblTotalVendas != null) {
            lblTotalVendas.setText(String.format("Total Vendido: R$ %.2f", totalVendido));
        }
        if (lblTotalLucro != null) {
            lblTotalLucro.setText(String.format("Lucro Total: R$ %.2f", totalLucro));
        }
    }

    private void mostrarErro(String mensagem) {
        lblStatus.setText("Erro: " + mensagem);
    }

    public void cleanup() {
        viewModel.shutdown();
    }
}