package br.com.grupo1.delivery.domain.frete;

import br.com.grupo1.delivery.domain.pedido.ItemPedido;
import br.com.grupo1.delivery.domain.pedido.Pedido;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Testes do Strategy de frete. */
class PoliticaDeFreteTest {

    @Test
    void gratisAcimaDoLimiteCobraSoAteOLimite() {
        PoliticaDeFrete frete = new FreteGratisAcimaDe(new BigDecimal("100"), new BigDecimal("8.00"));
        assertEquals(new BigDecimal("8.00"), frete.calcular(new BigDecimal("100.00"))); // igual a 100 ainda paga
        assertEquals(BigDecimal.ZERO, frete.calcular(new BigDecimal("100.01")));
    }

    @Test
    void freteFixoCobraSempre() {
        PoliticaDeFrete frete = new FreteFixo(new BigDecimal("10.00"));
        assertEquals(new BigDecimal("10.00"), frete.calcular(new BigDecimal("500.00")));
    }

    @Test
    void pedidoUsaAPoliticaQueRecebeu() {
        // mesmo pedido de R$ 120, duas políticas diferentes, e o Pedido não muda nada
        List<ItemPedido> itens = List.of(new ItemPedido("Combo", 2, new BigDecimal("60.00")));

        Pedido comFreteGratis = new Pedido("1", "r1", itens, FreteGratisAcimaDe.regraDoContrato(new BigDecimal("10.00")));
        Pedido comFreteFixo = new Pedido("2", "r1", itens, new FreteFixo(new BigDecimal("10.00")));

        assertEquals(new BigDecimal("120.00"), comFreteGratis.total());
        assertEquals(new BigDecimal("130.00"), comFreteFixo.total());
    }
}
