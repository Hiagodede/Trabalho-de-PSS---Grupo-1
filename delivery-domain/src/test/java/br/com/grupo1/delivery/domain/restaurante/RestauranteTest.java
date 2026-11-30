package br.com.grupo1.delivery.domain.restaurante;

import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testes do cardápio do restaurante. */
class RestauranteTest {

    private final Restaurante pizzaria = new Restaurante("pizzaria", "Pizzaria", true,
            new BigDecimal("30.00"), new BigDecimal("8.00"),
            List.of(new ItemCardapio("Pizza Calabresa", new BigDecimal("45.00")),
                    new ItemCardapio("Refrigerante 2L", new BigDecimal("12.00"))));

    @Test
    void buscaPratoPeloNumeroDoCardapio() {
        assertEquals("Refrigerante 2L", pizzaria.prato(2).nome());
        assertEquals(new BigDecimal("12.00"), pizzaria.prato(2).preco());
    }

    @Test
    void recusaPratoForaDoCardapio() {
        assertThrows(RegraDeNegocioException.class, () -> pizzaria.prato(0));
        assertThrows(RegraDeNegocioException.class, () -> pizzaria.prato(3));
    }

    @Test
    void recusaPrecoNegativoNoCardapio() {
        assertThrows(RegraDeNegocioException.class,
                () -> new ItemCardapio("Pizza", new BigDecimal("-1.00")));
    }
}
