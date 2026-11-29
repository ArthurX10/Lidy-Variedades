package com.loja.LidyVariedades.controller;

import com.loja.LidyVariedades.model.Categoria;
import com.loja.LidyVariedades.model.Marca;
import com.loja.LidyVariedades.model.Produto;
import com.loja.LidyVariedades.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping(value = {"/produtos", "/api/desktop/produtos"}, produces = "application/json")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    public ResponseEntity<List<Produto>> listarTodos(){
        return ResponseEntity.ok(produtoService.listarTodos());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<Produto>> listarPaginado(
            @PageableDefault(size = 20) Pageable pageable){
        return ResponseEntity.ok(produtoService.listarPaginado(pageable));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Produto>> buscarNome(@RequestParam String nome){
        return ResponseEntity.ok(produtoService.listarTodos().stream()
                .filter(p -> p.getNome().toLowerCase().contains(nome.toLowerCase()))
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id){
        return produtoService.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Produto> criar(@Valid @RequestBody Produto produto){
        Produto criado = produtoService.criar(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @Valid @RequestBody Produto dados){
        return produtoService.atualizar(id, dados)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<Categoria>> listarCategorias(){
        return ResponseEntity.ok(produtoService.listarCategorias());
    }

    @GetMapping("/marcas")
    public ResponseEntity<List<Marca>> listarMarcas(){
        return ResponseEntity.ok(produtoService.listarMarcas());
    }
}