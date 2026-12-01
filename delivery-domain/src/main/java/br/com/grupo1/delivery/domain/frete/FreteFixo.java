package br.com.grupo1.delivery.domain.frete;

import java.math.BigDecimal;

/** Sempre cobra a mesma taxa, não importa o valor do pedido. */
public record FreteFixo(BigDecimal taxa) implements PoliticaDeFrete {

    @Override
    public BigDecimal calcular(BigDecimal valorDosItens) {
        return taxa;
    }

    // o record já criaria esse método sozinho; escrevemos aqui para ficar claro que vem da interface
    @Override
    public BigDecimal taxa() {
        return taxa;
    }
}
