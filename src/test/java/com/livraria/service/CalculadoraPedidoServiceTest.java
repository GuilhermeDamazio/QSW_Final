package com.livraria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CalculadoraPedidoServiceTest {

    CalculadoraPedidoService service = new CalculadoraPedidoService();
    double valorBase = 100.00; // Valor base para facilitar as contas (100.00)

    // --- Testes da RN01 (Descontos por Fidelidade) ---

    @Test
    void testePerfilBasicoSemDesconto() {
        // Cenário: 0 anos de vínculo (< 1 ano) -> Desconto esperado: 0%
        double desconto = service.calcularDesconto(0, valorBase);
        assertEquals(0.00, desconto, "Menos de 1 ano não deve ter desconto");
    }

    @Test
    void testePerfilBronze3Porcento() {
        // Cenário: 2 anos (Entre 1 e 3) -> Desconto esperado: 3% (3.00)
        double desconto = service.calcularDesconto(2, valorBase);
        assertEquals(3.00, desconto, 0.001, "Perfil Bronze deve ter 3% de desconto");
    }

    @Test
    void testePerfilPrata5Porcento() {
        // Cenário: 4 anos (Entre 3 e 5) -> Desconto esperado: 5% (5.00)
        double desconto = service.calcularDesconto(4, valorBase);
        assertEquals(5.00, desconto, 0.001, "Perfil Prata deve ter 5% de desconto");
    }
    
    @Test
    void testePerfilPrataLimiteSuperior() {
         // Cenário: Exatamente 5 anos -> Ainda deve ser Prata (5%)
         double desconto = service.calcularDesconto(5, valorBase);
         assertEquals(5.00, desconto, 0.001, "Exatamente 5 anos deve manter o perfil Prata");
    }

    @Test
    void testePerfilOuro10Porcento() {
        // Cenário: 6 anos (> 5) -> Desconto esperado: 10% (10.00)
        double desconto = service.calcularDesconto(6, valorBase);
        assertEquals(10.00, desconto, 0.001, "Perfil Ouro deve ter 10% de desconto");
    }

    // --- Testes da RN02 (Cálculo de Frete) ---

    @Test
    void testeFreteIsentoSP() {
        // Cenário: Estado SP -> Frete grátis (0.00)
        double frete = service.calcularFrete("SP", "Sudeste", valorBase);
        assertEquals(0.00, frete, 0.001, "SP deve ter frete grátis");
    }

    @Test
    void testeFreteSudesteNaoSP() {
        // Cenário: MG (Sudeste) -> 5% (5.00)
        double frete = service.calcularFrete("MG", "Sudeste", valorBase);
        assertEquals(5.00, frete, 0.001, "Sudeste (fora SP) deve ser 5%");
    }

    @Test
    void testeFreteOutrasRegioes() {
        // Cenário: BA (Nordeste) -> 8% (8.00)
        double frete = service.calcularFrete("BA", "Nordeste", valorBase);
        assertEquals(8.00, frete, 0.001, "Outras regiões devem ser 8%");
    }
}