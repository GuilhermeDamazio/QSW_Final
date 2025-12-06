package com.livraria.service;

import java.util.Arrays;
import java.util.Collections; // Importa recursos de Mock

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class) // Habilita o Mockito no JUnit 5
class PedidoUseCaseTest {

    @Mock SistemaPagamento pagamentoMock; // Mock (Dublê do sistema de pagamento)
    @Mock SistemaEstoque estoqueMock;     // Mock (Dublê do sistema de estoque)
    
    CalculadoraPedidoService calculadoraReal = new CalculadoraPedidoService(); // Usamos a lógica real aqui
    PedidoUseCase pedidoUseCase; // O objeto que vamos testar

    @BeforeEach
    void setup() {
        // Injeta os mocks e a calculadora real no nosso caso de uso
        pedidoUseCase = new PedidoUseCase(calculadoraReal, pagamentoMock, estoqueMock);
    }

    // --- GRUPO 1: SP (Frete Grátis) - CT01 a CT04 ---

    @Test
    void testeCT01_FluxoPrincipal_SP_Basico() {
        // Cenário (Arrange): Cliente < 1 ano, SP
        Cliente cliente = new Cliente("João", 0); 
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro A"), 100.00, "SP", "Sudeste");

        // STUB: Ensinamos o Mock a dizer "SIM" (Pagamento Aprovado)
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação (Act)
        pedidoUseCase.processarPedido(pedido);

        // Verificação (Assert): RN01(0%), RN02(Isento), Status Confirmado
        assertEquals("Confirmado", pedido.status);
        assertEquals(0.00, pedido.valorFrete, "Frete SP deve ser 0");
        assertEquals(0.00, pedido.valorDesconto, "Perfil Básico sem desconto");
        assertEquals(100.00, pedido.valorTotal);
        
        // Verifica se o estoque foi chamado (Comportamento)
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    @Test
    void testeCT02_SP_Bronze() {
        // CT02: 1 a 3 anos (2), SP. Esperado: Desc 3%
        Cliente cliente = new Cliente("Ana", 2);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro A"), 100.00, "SP", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);
        pedidoUseCase.processarPedido(pedido);

        assertEquals(3.00, pedido.valorDesconto, "Bronze deve ter 3%");
        assertEquals("Confirmado", pedido.status);
    }

    // --- GRUPO 2: MG (Sudeste 5%) - CT05 a CT08 ---

    @Test
    void testeCT06_MG_Bronze() {
        // CT06: 1 a 3 anos (2), MG. Esperado: Desc 3%, Frete 5%
        Cliente cliente = new Cliente("Bia", 2);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro B"), 100.00, "MG", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);
        pedidoUseCase.processarPedido(pedido);

        assertEquals(5.00, pedido.valorFrete, "MG deve ter 5% frete");
        assertEquals(3.00, pedido.valorDesconto, "Bronze 3%");
        // Total = 100 - 3 + 5 = 102
        assertEquals(102.00, pedido.valorTotal);
        assertEquals("Confirmado", pedido.status);
    }

    // --- GRUPO 3: AM (Outros 8%) - CT09 a CT012 ---
    
    @Test
    void testeCT12_AM_Ouro() {
        // CT12: > 5 anos (6), AM. Esperado: Desc 10%, Frete 8%
        Cliente cliente = new Cliente("Carlos", 6);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro C"), 100.00, "AM", "Norte");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);
        pedidoUseCase.processarPedido(pedido);

        assertEquals(8.00, pedido.valorFrete, "AM deve ter 8% frete");
        assertEquals(10.00, pedido.valorDesconto, "Ouro 10%");
        // Total = 100 - 10 + 8 = 98
        assertEquals(98.00, pedido.valorTotal);
    }

    // --- GRUPO 4: Fluxos de Exceção de Pagamento (Cancelado) - CT13 a CT24 ---

    @Test
    void testeCT13_PagamentoRecusado() {
        // CT13: Cliente Básico, SP, mas Pagamento Recusado
        Cliente cliente = new Cliente("Devedor", 0);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro D"), 100.00, "SP", "Sudeste");

        // STUB: Ensinamos o Mock a dizer "NÃO" (Recusado)
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        // Verificação: Status deve ser Cancelado
        assertEquals("Cancelado", pedido.status);
        
        // Verifica que o estoque NÃO foi atualizado 
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    // --- GRUPO 5: Carrinho Vazio - CT025 ---

    @Test
    void testeCT025_CarrinhoVazio() {
        Cliente cliente = new Cliente("Teste", 1);
        // Lista vazia
        Pedido pedido = new Pedido(cliente, Collections.emptyList(), 0.0, "SP", "Sudeste");

        // Espera-se que lance IllegalArgumentException
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            pedidoUseCase.processarPedido(pedido);
        });

        assertEquals("Carrinho vazio!", exception.getMessage());
    }
}