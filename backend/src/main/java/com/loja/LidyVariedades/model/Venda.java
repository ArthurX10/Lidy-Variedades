package com.loja.LidyVariedades.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "vendas")
public class Venda{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenda> itensVenda = new ArrayList<>();

    private BigDecimal totalVenda = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING)
    private FormaPagamento formaPagamento;
    private LocalDateTime dataVenda = LocalDateTime.now();
    private BigDecimal lucro = BigDecimal.ZERO;


    public Venda(){}

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}

    public Cliente getCliente(){return cliente;}
    public void setCliente(Cliente cliente){this.cliente = cliente;}

    public List<ItemVenda> getItensVenda(){return itensVenda;}
    public void setItensVenda(List<ItemVenda> itensVenda){this.itensVenda = itensVenda;}

    public BigDecimal getTotalVenda(){return totalVenda;}
    public void setTotalVenda(BigDecimal TotalVenda){this.totalVenda = TotalVenda;}

    public FormaPagamento getFormaPagamento(){return formaPagamento;}
    public void setFormaPagamento(FormaPagamento formaPagamento){this.formaPagamento = formaPagamento;}

    public LocalDateTime getDataVenda(){return dataVenda;}
    public void setDataVenda(LocalDateTime dataVenda){this.dataVenda = dataVenda;}
    
    public BigDecimal getLucro(){return lucro;}
    public void setLucro(BigDecimal lucro){this.lucro = lucro;}


}