package com.loja.LidyVariedades.controller;

import com.loja.LidyVariedades.model.Categoria;
import com.loja.LidyVariedades.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = {"/categorias", "/api/desktop/categorias"}, produces = "application/json")
public class CategoriaController {
    
    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping
    public List<Categoria> listarTodas(){
        return categoriaRepository.findAll();
    }
    
}