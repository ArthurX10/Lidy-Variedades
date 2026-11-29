package com.loja.LidyVariedades.repository;
import com.loja.LidyVariedades.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;


public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByNomeContainingIgnoreCase(String nome);
    List<Produto> findByQuantidadeEstoqueLessThanEqual(Integer quantidade);
    
    Page<Produto> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
    
    boolean existsByNomeAndMarcaAndCategoria(String nome, com.loja.LidyVariedades.model.Marca marca, com.loja.LidyVariedades.model.Categoria categoria);
    
    @Query("SELECT p FROM Produto p " +
           "WHERE (:search IS NULL OR p.nome ILIKE %:search%) " +
           "AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId) " +
           "AND (:marcaId IS NULL OR p.marca.id = :marcaId) " +
           "AND (:estoqueBaixo IS NULL OR p.quantidadeEstoque <= p.estoqueMinimo) " +
           "ORDER BY p.nome ASC")
    Page<Produto> findWithFiltros(String search, Long categoriaId, Long marcaId, Boolean estoqueBaixo, Pageable pageable);
}