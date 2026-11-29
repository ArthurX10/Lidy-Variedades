package com.loja.LidyVariedades.service;

import com.loja.LidyVariedades.model.Categoria;
import com.loja.LidyVariedades.model.Marca;
import com.loja.LidyVariedades.model.Produto;
import com.loja.LidyVariedades.repository.CategoriaRepository;
import com.loja.LidyVariedades.repository.MarcaRepository;
import com.loja.LidyVariedades.repository.ProdutoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;

    @Autowired
    public ProdutoService(ProdutoRepository produtoRepository,
                          CategoriaRepository categoriaRepository,
                          MarcaRepository marcaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Produto> listarPaginado(Pageable pageable) {
        return produtoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Produto> buscarPorNome(String nome, Pageable pageable) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Produto> buscarComFiltros(String search, Long categoriaId, Long marcaId, Boolean estoqueBaixo, Pageable pageable) {
        return produtoRepository.findWithFiltros(search, categoriaId, marcaId, estoqueBaixo, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Produto> buscarPorId(Long id) {
        return produtoRepository.findById(id);
    }

    public Produto criar(@Valid Produto produto) {
        prepararProduto(produto);
        // Verificar duplicata por nome + marca + categoria
        if (produtoRepository.existsByNomeAndMarcaAndCategoria(produto.getNome(), produto.getMarca(), produto.getCategoria())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto com mesmo nome, marca e categoria já existe.");
        }
        return produtoRepository.save(produto);
    }

    public Optional<Produto> atualizar(Long id, @Valid Produto dados) {
        return produtoRepository.findById(id)
                .map(existente -> {
                    existente.setNome(dados.getNome());
                    existente.setDescricao(dados.getDescricao());
                    existente.setImagemUrl(dados.getImagemUrl());
                    existente.setCodigoReferencia(dados.getCodigoReferencia());
                    existente.setPrecoCusto(dados.getPrecoCusto());
                    existente.setPrecoVenda(dados.getPrecoVenda());
                    existente.setPrecoPromocional(dados.getPrecoPromocional());
                    existente.setQuantidadeEstoque(dados.getQuantidadeEstoque());
                    existente.setEstoqueMinimo(dados.getEstoqueMinimo());
                    existente.setMarca(dados.getMarca());
                    existente.setCategoria(dados.getCategoria());
                    prepararProduto(existente);
                    return produtoRepository.save(existente);
                });
    }

    public void deletar(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new EntityNotFoundException("Produto não encontrado: " + id);
        }
        produtoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Marca> listarMarcas() {
        return marcaRepository.findAll();
    }

    private void prepararProduto(Produto produto) {
        // Permite remover promoção enviando null, 0 ou valor negativo
        if (produto.getPrecoPromocional() != null && produto.getPrecoPromocional().compareTo(BigDecimal.ZERO) <= 0) {
            produto.setPrecoPromocional(null);
        }
        if (produto.getPrecoPromocional() != null
                && produto.getPrecoPromocional().compareTo(produto.getPrecoVenda()) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O preco promocional precisa ser menor que o preco de venda."
            );
        }

        if (produto.getCategoria() != null && produto.getCategoria().getId() != null) {
            produto.setCategoria(categoriaRepository.findById(produto.getCategoria().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria invalida.")));
        } else {
            produto.setCategoria(null);
        }

        if (produto.getMarca() != null && produto.getMarca().getId() != null) {
            produto.setMarca(marcaRepository.findById(produto.getMarca().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Marca invalida.")));
        } else {
            produto.setMarca(null);
        }
    }
}