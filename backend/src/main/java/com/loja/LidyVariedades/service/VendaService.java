package com.loja.LidyVariedades.service;

import com.loja.LidyVariedades.model.Cliente;
import com.loja.LidyVariedades.model.FormaPagamento;
import com.loja.LidyVariedades.model.ItemVenda;
import com.loja.LidyVariedades.model.ItemVendaRequest;
import com.loja.LidyVariedades.model.Produto;
import com.loja.LidyVariedades.model.Venda;
import com.loja.LidyVariedades.repository.ClienteRepository;
import com.loja.LidyVariedades.repository.ProdutoRepository;
import com.loja.LidyVariedades.repository.VendaRepository;
import com.loja.LidyVariedades.model.VendaRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;

    @Autowired
    public VendaService(VendaRepository vendaRepository,
                        ProdutoRepository produtoRepository,
                        ClienteRepository clienteRepository) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Venda> listarTodos() {
        return vendaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Venda> listarPaginado(Pageable pageable) {
        return vendaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Venda> buscarPorId(Long id) {
        return vendaRepository.findById(id);
    }

    public Venda criar(Venda venda, List<ItemVendaRequest> itens, boolean decrementarEstoque) {
        validarFormaPagamento(venda.getFormaPagamento());

        if (venda.getCliente() != null && venda.getCliente().getId() != null) {
            Cliente cliente = clienteRepository.findById(venda.getCliente().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado: " + venda.getCliente().getId()));
            venda.setCliente(cliente);
        }

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal custoTotal = BigDecimal.ZERO;

        for (ItemVendaRequest itemRequest : itens) {
            Produto produto = produtoRepository.findById(itemRequest.getProdutoId())
                    .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado: " + itemRequest.getProdutoId()));

            if (decrementarEstoque) {
                if (produto.getQuantidadeEstoque() < itemRequest.getQuantidade()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estoque insuficiente para o produto: " + produto.getNome());
                }
                produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - itemRequest.getQuantidade());
                produtoRepository.save(produto);
            }

            ItemVenda itemVenda = new ItemVenda();
            itemVenda.setVenda(venda);
            itemVenda.setProduto(produto);
            itemVenda.setQuantidade(itemRequest.getQuantidade());

            BigDecimal precoUnitario = produto.getPrecoPromocional();
            if (precoUnitario == null || precoUnitario.compareTo(produto.getPrecoVenda()) >= 0) {
                precoUnitario = produto.getPrecoVenda();
            }
            itemVenda.setPrecoUnitario(precoUnitario);
            itemVenda.setPrecoCusto(produto.getPrecoCusto());

            venda.getItensVenda().add(itemVenda);

            total = total.add(precoUnitario.multiply(BigDecimal.valueOf(itemRequest.getQuantidade())));
            custoTotal = custoTotal.add(produto.getPrecoCusto().multiply(BigDecimal.valueOf(itemRequest.getQuantidade())));
        }

        venda.setTotalVenda(total);
        venda.setLucro(total.subtract(custoTotal));
        venda.setDataVenda(LocalDateTime.now());

        return vendaRepository.save(venda);
    }

    public void deletar(Long id) {
        if (!vendaRepository.existsById(id)) {
            throw new EntityNotFoundException("Venda não encontrada: " + id);
        }
        vendaRepository.deleteById(id);
    }

    private void validarFormaPagamento(FormaPagamento formaPagamento) {
        if (formaPagamento == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Forma de pagamento é obrigatória");
        }
    }
}