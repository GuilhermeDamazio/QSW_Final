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

    @Test
    void testeCT03_SP_Prata() {
        // CT03: Cliente com 4 anos de vínculo (Perfil Prata: 3 a 5 anos)
        // Local: SP (Frete Grátis)
        // Regra Esperada: 5% de desconto + Frete 0
        
        Cliente cliente = new Cliente("Carlos", 4); 
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro B"), 100.00, "SP", "Sudeste");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals("Confirmado", pedido.status);
        assertEquals(5.00, pedido.valorDesconto, 0.001, "Perfil Prata deve ter 5% de desconto");
        assertEquals(0.00, pedido.valorFrete, 0.001, "Frete para SP deve ser isento");
        
        // Cálculo: 100.00 (Item) - 5.00 (Desconto) + 0.00 (Frete) = 95.00
        assertEquals(95.00, pedido.valorTotal, 0.001, "Valor total incorreto para perfil Prata/SP");
        
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    @Test
    void testeCT04_SP_Ouro() {
        // CT04: Cliente com 6 anos de vínculo (Perfil Ouro: > 5 anos)
        // Local: SP (Frete Grátis)
        // Regra Esperada: 10% de desconto + Frete 0

        Cliente cliente = new Cliente("Daniela", 6);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro C"), 100.00, "SP", "Sudeste");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals("Confirmado", pedido.status);
        assertEquals(10.00, pedido.valorDesconto, 0.001, "Perfil Ouro deve ter 10% de desconto");
        assertEquals(0.00, pedido.valorFrete, 0.001, "Frete para SP deve ser isento");

        // Cálculo: 100.00 (Item) - 10.00 (Desconto) + 0.00 (Frete) = 90.00
        assertEquals(90.00, pedido.valorTotal, 0.001, "Valor total incorreto para perfil Ouro/SP");
        
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    // --- GRUPO 2: MG (Sudeste 5%) - CT05 a CT08 ---

    @Test
    void testeCT05_MG_Basico() {
        // CT05: Cliente < 1 ano (0), MG. 
        // Esperado: Desc 0% (Básico), Frete 5% (Sudeste)
        Cliente cliente = new Cliente("Teste Basic", 0);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro A"), 100.00, "MG", "Sudeste");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals(5.00, pedido.valorFrete, "MG deve ter 5% frete");
        assertEquals(0.00, pedido.valorDesconto, "Básico 0% desconto");
        
        // Cálculo: 100.00 (Item) - 0.00 (Desc) + 5.00 (Frete) = 105.00
        assertEquals(105.00, pedido.valorTotal, "Total incorreto para Básico/MG");
        assertEquals("Confirmado", pedido.status);
        
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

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

    @Test
    void testeCT07_MG_Prata() {
        // CT07: Cliente entre 3 e 5 anos (4), MG. 
        // Esperado: Desc 5% (Prata), Frete 5% (Sudeste)
        Cliente cliente = new Cliente("Teste Prata", 4);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro C"), 100.00, "MG", "Sudeste");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals(5.00, pedido.valorFrete, "MG deve ter 5% frete");
        assertEquals(5.00, pedido.valorDesconto, "Prata deve ter 5% desconto");
        
        // Cálculo: 100.00 (Item) - 5.00 (Desc) + 5.00 (Frete) = 100.00
        assertEquals(100.00, pedido.valorTotal, "Total incorreto para Prata/MG");
        assertEquals("Confirmado", pedido.status);
        
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    @Test
    void testeCT08_MG_Ouro() {
        // CT08: Cliente > 5 anos (6), MG. 
        // Esperado: Desc 10% (Ouro), Frete 5% (Sudeste)
        Cliente cliente = new Cliente("Teste Ouro", 6);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro D"), 100.00, "MG", "Sudeste");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals(5.00, pedido.valorFrete, "MG deve ter 5% frete");
        assertEquals(10.00, pedido.valorDesconto, "Ouro deve ter 10% desconto");
        
        // Cálculo: 100.00 (Item) - 10.00 (Desc) + 5.00 (Frete) = 95.00
        assertEquals(95.00, pedido.valorTotal, "Total incorreto para Ouro/MG");
        assertEquals("Confirmado", pedido.status);
        
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    // --- GRUPO 3: AM (Outros 8%) - CT09 a CT012 ---
    @Test
    void testeCT09_AM_Basico() {
        // CT09: Cliente < 1 ano (0), AM (Norte/Outras Regiões).
        // Esperado: Desc 0% (Básico), Frete 8% (Outras Regiões)
        Cliente cliente = new Cliente("Teste Basic AM", 0);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro A"), 100.00, "AM", "Norte");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals(8.00, pedido.valorFrete, "AM deve ter 8% frete");
        assertEquals(0.00, pedido.valorDesconto, "Básico 0% desconto");

        // Cálculo: 100.00 (Item) - 0.00 (Desc) + 8.00 (Frete) = 108.00
        assertEquals(108.00, pedido.valorTotal, "Total incorreto para Básico/AM");
        assertEquals("Confirmado", pedido.status);
        
        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    @Test
    void testeCT10_AM_Bronze() {
        // CT10: Cliente entre 1 e 3 anos (2), AM.
        // Esperado: Desc 3% (Bronze), Frete 8% (Outras Regiões)
        Cliente cliente = new Cliente("Teste Bronze AM", 2);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro B"), 100.00, "AM", "Norte");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals(8.00, pedido.valorFrete, "AM deve ter 8% frete");
        assertEquals(3.00, pedido.valorDesconto, "Bronze deve ter 3% desconto");

        // Cálculo: 100.00 (Item) - 3.00 (Desc) + 8.00 (Frete) = 105.00
        assertEquals(105.00, pedido.valorTotal, "Total incorreto para Bronze/AM");
        assertEquals("Confirmado", pedido.status);

        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }

    @Test
    void testeCT11_AM_Prata() {
        // CT11: Cliente entre 3 e 5 anos (4), AM.
        // Esperado: Desc 5% (Prata), Frete 8% (Outras Regiões)
        Cliente cliente = new Cliente("Teste Prata AM", 4);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro C"), 100.00, "AM", "Norte");

        // STUB: Pagamento Aprovado
        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(true);

        // Ação
        pedidoUseCase.processarPedido(pedido);

        // Verificações
        assertEquals(8.00, pedido.valorFrete, "AM deve ter 8% frete");
        assertEquals(5.00, pedido.valorDesconto, "Prata deve ter 5% desconto");

        // Cálculo: 100.00 (Item) - 5.00 (Desc) + 8.00 (Frete) = 103.00
        assertEquals(103.00, pedido.valorTotal, "Total incorreto para Prata/AM");
        assertEquals("Confirmado", pedido.status);

        verify(estoqueMock).atualizarEstoque(pedido.itens);
    }
    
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

    @Test
    void testeCT14_SP_Bronze_PagamentoRecusado() {
        // CT14: Perfil Bronze (2 anos), SP. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT14", 2);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro A"), 100.00, "SP", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT15_SP_Prata_PagamentoRecusado() {
        // CT15: Perfil Prata (4 anos), SP. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT15", 4);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro B"), 100.00, "SP", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT16_SP_Ouro_PagamentoRecusado() {
        // CT16: Perfil Ouro (6 anos), SP. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT16", 6);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro C"), 100.00, "SP", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT17_MG_Basico_PagamentoRecusado() {
        // CT17: Perfil Básico (0 anos), MG. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT17", 0);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro D"), 100.00, "MG", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT18_MG_Bronze_PagamentoRecusado() {
        // CT18: Perfil Bronze (2 anos), MG. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT18", 2);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro E"), 100.00, "MG", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT19_MG_Prata_PagamentoRecusado() {
        // CT19: Perfil Prata (4 anos), MG. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT19", 4);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro F"), 100.00, "MG", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT20_MG_Ouro_PagamentoRecusado() {
        // CT20: Perfil Ouro (6 anos), MG. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT20", 6);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro G"), 100.00, "MG", "Sudeste");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT21_AM_Basico_PagamentoRecusado() {
        // CT21: Perfil Básico (0 anos), AM. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT21", 0);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro H"), 100.00, "AM", "Norte");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT22_AM_Bronze_PagamentoRecusado() {
        // CT22: Perfil Bronze (2 anos), AM. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT22", 2);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro I"), 100.00, "AM", "Norte");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT23_AM_Prata_PagamentoRecusado() {
        // CT23: Perfil Prata (4 anos), AM. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT23", 4);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro J"), 100.00, "AM", "Norte");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
        verify(estoqueMock, never()).atualizarEstoque(any());
    }

    @Test
    void testeCT24_AM_Ouro_PagamentoRecusado() {
        // CT24: Perfil Ouro (6 anos), AM. Pagamento Recusado.
        Cliente cliente = new Cliente("Teste CT24", 6);
        Pedido pedido = new Pedido(cliente, Arrays.asList("Livro K"), 100.00, "AM", "Norte");

        when(pagamentoMock.processarPagamento(anyDouble())).thenReturn(false);

        pedidoUseCase.processarPedido(pedido);

        assertEquals("Cancelado", pedido.status);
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