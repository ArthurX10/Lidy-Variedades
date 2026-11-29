package com.loja.LidyVariedades.controller;

import com.loja.LidyVariedades.model.ItemVendaRequest;
import com.loja.LidyVariedades.model.Venda;
import com.loja.LidyVariedades.model.VendaRequest;
import com.loja.LidyVariedades.service.VendaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = {"/vendas", "/api/desktop/vendas"}, produces = "application/json")
public class VendaController {

    @Autowired
    private VendaService vendaService;

    @GetMapping 
    public ResponseEntity<List<Venda>> listarTodos(){
        return ResponseEntity.ok(vendaService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venda> buscarPorId(@PathVariable Long id){
        return vendaService.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping 
    public ResponseEntity<Venda> criar(@Valid @RequestBody VendaRequest request ){
        Venda venda = new Venda();
        venda.setFormaPagamento(request.getFormaPagamento());
        if (request.getClienteId() != null) {
            var cliente = new com.loja.LidyVariedades.model.Cliente();
            cliente.setId(request.getClienteId());
            venda.setCliente(cliente);
        }

        var itens = request.getItens().stream()
                .map(item -> new ItemVendaRequest(item.getProdutoId(), item.getQuantidade()))
                .collect(Collectors.toList());

        Venda vendaSalva = vendaService.criar(venda, itens, true);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaSalva);
    }

    @PostMapping(value = "/catalogo/vendas")
    public ResponseEntity<Venda> criarPublica(@Valid @RequestBody VendaRequest request) {
        Venda venda = new Venda();
        venda.setFormaPagamento(request.getFormaPagamento());
        if (request.getClienteId() != null) {
            var cliente = new com.loja.LidyVariedades.model.Cliente();
            cliente.setId(request.getClienteId());
            venda.setCliente(cliente);
        }

        var itens = request.getItens().stream()
                .map(item -> new ItemVendaRequest(item.getProdutoId(), item.getQuantidade()))
                .collect(Collectors.toList());

        Venda vendaSalva = vendaService.criar(venda, itens, false);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaSalva);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        vendaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}