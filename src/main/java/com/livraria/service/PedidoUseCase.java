package com.livraria.service;

public class PedidoUseCase {

    // Dependências
    private CalculadoraPedidoService calculadora;
    private SistemaPagamento sistemaPagamento; // Será Mockado
    private SistemaEstoque sistemaEstoque;     // Será Mockado

    // Construtor para Injeção de Dependência (Crucial para testes)
    public PedidoUseCase(CalculadoraPedidoService calc, SistemaPagamento pgto, SistemaEstoque estoque) {
        this.calculadora = calc;
        this.sistemaPagamento = pgto;
        this.sistemaEstoque = estoque;
    }

    public void processarPedido(Pedido pedido) {
        // Fluxo de Exceção CT025: Carrinho vazio
        if (pedido.itens == null || pedido.itens.isEmpty()) {
            throw new IllegalArgumentException("Carrinho vazio!");
        }

        // 1. Calcular RN01 (Desconto) e RN02 (Frete)
        pedido.valorFrete = calculadora.calcularFrete(pedido.estadoEntrega, pedido.regiaoEntrega, pedido.valorItens);
        pedido.valorDesconto = calculadora.calcularDesconto(pedido.cliente.anosVinculo, pedido.valorItens);
        
        pedido.valorTotal = (pedido.valorItens - pedido.valorDesconto) + pedido.valorFrete;

        // 2. Processar Pagamento (Mock define se aprova ou recusa)
        boolean pagamentoAprovado = sistemaPagamento.processarPagamento(pedido.valorTotal);

        if (pagamentoAprovado) {
            // Fluxo Principal e Alternativos (CT01 a CT12)
            sistemaEstoque.atualizarEstoque(pedido.itens); // Atualiza estoque
            pedido.status = "Confirmado";
        } else {
            // Fluxo de Exceção (CT13 a CT24)
            pedido.status = "Cancelado";
        }
    }
}