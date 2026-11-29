package com.loja.LidyVariedades.model;

import java.util.List;

public class VendaRequest {
    private Long clienteId;
    private FormaPagamento formaPagamento;
    private List<ItemVendaRequest> itens;

    public Long getClienteId(){return clienteId;}
    public void setClienteId(Long clienteId){this.clienteId = clienteId;}
    public FormaPagamento getFormaPagamento(){return formaPagamento;}
    public void setFormaPagamento(FormaPagamento formaPagamento){this.formaPagamento = formaPagamento;}
    public List<ItemVendaRequest> getItens(){return itens;}
    public void setItens(List<ItemVendaRequest> itens){this.itens = itens;}

}
