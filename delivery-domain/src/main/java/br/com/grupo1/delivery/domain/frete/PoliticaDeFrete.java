package br.com.grupo1.delivery.domain.frete;

import java.math.BigDecimal;

/**
 * Padrão Strategy: o jeito de calcular o frete. Cada restaurante escolhe a sua política
 * e o Pedido só chama calcular(), sem saber qual é.
 */
public interface PoliticaDeFrete {

    /** Quanto de frete cobrar para esse valor de itens. */
    BigDecimal calcular(BigDecimal valorDosItens);

    /** A taxa normal, para mostrar no cardápio. */
    BigDecimal taxa();
}
