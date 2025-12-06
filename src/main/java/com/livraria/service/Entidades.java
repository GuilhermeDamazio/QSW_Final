package com.livraria.service;

import java.util.List;

// --- Entidades (Dados) ---

class Cliente {
    String nome;
    int anosVinculo; // Usado na RN01
    
    public Cliente(String nome, int anosVinculo) {
        this.nome = nome;
        this.anosVinculo = anosVinculo;
    }
}

class Pedido {
    Cliente cliente;
    List<String> itens;
    double valorItens;
    String estadoEntrega; // SP, MG, AM...
    String regiaoEntrega; // Sudeste, Norte...
    
    // Resultados do processamento
    double valorFrete;
    double valorDesconto;
    double valorTotal;
    String status; // "Confirmado", "Cancelado", "Entregue"

    public Pedido(Cliente cliente, List<String> itens, double valorItens, String estado, String regiao) {
        this.cliente = cliente;
        this.itens = itens;
        this.valorItens = valorItens;
        this.estadoEntrega = estado;
        this.regiaoEntrega = regiao;
        this.status = "Em Processamento";
    }
}

// --- Interfaces para Mock (Dependências Externas) ---

interface SistemaPagamento {
    // Retorna true se aprovado, false se recusado
    boolean processarPagamento(double valor); 
}

interface SistemaEstoque {
    void atualizarEstoque(List<String> itens);
}