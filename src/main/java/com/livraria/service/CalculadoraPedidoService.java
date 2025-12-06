package com.livraria.service;

public class CalculadoraPedidoService {

    /**
     * RN01: Regra de Desconto por Fidelidade
     * - Menos de 1 ano (Básico): 0%
     * - De 1 a 3 anos (Bronze): 3%
     * - De 3 a 5 anos (Prata): 5%
     * - Acima de 5 anos (Ouro): 10%
     */
    public double calcularDesconto(int anosVinculo, double valorPedido) {
        double percentual = 0.0;

        if (anosVinculo < 1) {
            percentual = 0.0;
        } 
        // Cobre o intervalo de 1 até antes de completar 3
        else if (anosVinculo >= 1 && anosVinculo < 3) {
            percentual = 0.03;
        } 
        // Cobre de 3 até 5 inclusive
        else if (anosVinculo >= 3 && anosVinculo <= 5) {
            percentual = 0.05;
        } 
        // Acima de 5 anos
        else {
            percentual = 0.10;
        }

        return valorPedido * percentual;
    }

    /**
     * RN02: Regra de Cálculo de Frete
     * - Estado SP: Isento
     * - Região Sudeste (exceto SP): 5%
     * - Demais regiões: 8%
     */
    public double calcularFrete(String estado, String regiao, double valorPedido) {
        // Ignora maiúsculas/minúsculas (sp, SP, Sp)
        if ("SP".equalsIgnoreCase(estado)) {
            return 0.0;
        } 
        else if ("Sudeste".equalsIgnoreCase(regiao)) {
            return valorPedido * 0.05;
        } 
        else {
            return valorPedido * 0.08;
        }
    }
}