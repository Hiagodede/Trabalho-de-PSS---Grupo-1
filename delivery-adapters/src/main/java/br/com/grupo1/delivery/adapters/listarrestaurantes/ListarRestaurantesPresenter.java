package br.com.grupo1.delivery.adapters.listarrestaurantes;

import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantesSaida;
import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantesSaida.Prato;
import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantesSaida.RestauranteResumo;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Transforma a lista de restaurantes no texto do cardápio mostrado no terminal. */
public class ListarRestaurantesPresenter {

    public String apresentar(ListarRestaurantesSaida saida) {
        StringBuilder texto = new StringBuilder("Restaurantes:\n");
        for (RestauranteResumo restaurante : saida.restaurantes()) {
            texto.append("\n").append(restaurante.nome()).append("  (id: ").append(restaurante.id()).append(")\n");
            if (restaurante.aberto()) {
                texto.append("   Aberto - pedido mínimo R$ ").append(reais(restaurante.pedidoMinimo()))
                        .append(", taxa de entrega R$ ").append(reais(restaurante.taxaDeEntrega())).append('\n');
            } else {
                texto.append("   FECHADO - não aceita pedidos agora\n");
            }
            for (Prato prato : restaurante.cardapio()) {
                texto.append("   ").append(prato.numero()).append(". ").append(prato.nome())
                        .append(" - R$ ").append(reais(prato.preco())).append('\n');
            }
        }
        return texto.toString();
    }

    private static String reais(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toString().replace('.', ',');
    }
}
