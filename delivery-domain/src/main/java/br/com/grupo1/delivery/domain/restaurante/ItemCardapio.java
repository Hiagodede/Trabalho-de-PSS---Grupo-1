package br.com.grupo1.delivery.domain.restaurante;

import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import java.math.BigDecimal;

/** Um prato do cardápio do restaurante. O preço do pedido vem daqui, não do cliente. */
public record ItemCardapio(String nome, BigDecimal preco) {

    public ItemCardapio {
        if (preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraDeNegocioException("O preço do prato não pode ser negativo.");
        }
    }
}
