package br.com.grupo1.delivery.domain.restaurante;

import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.List;

public record Restaurante(String id, String nome, boolean aberto, BigDecimal pedidoMinimo, BigDecimal taxaDeEntrega,
                          List<ItemCardapio> cardapio) {

    public Restaurante {
        cardapio = List.copyOf(cardapio);
    }

    public boolean aceitaPedidoDe(BigDecimal valorDosItens) {
      return aberto && valorDosItens.compareTo(pedidoMinimo) >= 0;
    }

    /** Busca o prato pelo número mostrado no cardápio (começa em 1). */
    public ItemCardapio prato(int numero) {
        if (numero < 1 || numero > cardapio.size()) {
            throw new RegraDeNegocioException("O prato " + numero + " não existe no cardápio de " + nome + ".");
        }
        return cardapio.get(numero - 1);
    }
}
