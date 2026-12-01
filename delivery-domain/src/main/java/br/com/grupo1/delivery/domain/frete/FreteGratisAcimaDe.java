package br.com.grupo1.delivery.domain.frete;

import java.math.BigDecimal;

/** Cobra a taxa, mas fica de graça quando os itens passam do limite. */
public record FreteGratisAcimaDe(BigDecimal limite, BigDecimal taxa) implements PoliticaDeFrete {

    /** A regra do contrato do grupo: grátis acima de R$ 100. */
    public static FreteGratisAcimaDe regraDoContrato(BigDecimal taxa) {
        return new FreteGratisAcimaDe(new BigDecimal("100"), taxa);
    }

    @Override
    public BigDecimal calcular(BigDecimal valorDosItens) {
        if (valorDosItens.compareTo(limite) > 0) {
            return BigDecimal.ZERO;
        }
        return taxa;
    }

    // o record já criaria esse método sozinho; escrevemos aqui para ficar claro que vem da interface
    @Override
    public BigDecimal taxa() {
        return taxa;
    }
}
