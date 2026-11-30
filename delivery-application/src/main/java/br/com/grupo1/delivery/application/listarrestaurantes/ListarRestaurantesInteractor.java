package br.com.grupo1.delivery.application.listarrestaurantes;

import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantesSaida.Prato;
import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantesSaida.RestauranteResumo;
import br.com.grupo1.delivery.application.repositorio.RestauranteRepositorio;
import br.com.grupo1.delivery.domain.restaurante.ItemCardapio;
import br.com.grupo1.delivery.domain.restaurante.Restaurante;
import java.util.ArrayList;
import java.util.List;

/** Implementação do caso de uso: lista os restaurantes com o cardápio numerado. */
public class ListarRestaurantesInteractor implements ListarRestaurantes {

    private final RestauranteRepositorio restauranteRepositorio;

    public ListarRestaurantesInteractor(RestauranteRepositorio restauranteRepositorio) {
        this.restauranteRepositorio = restauranteRepositorio;
    }

    @Override
    public ListarRestaurantesSaida executar() {
        List<RestauranteResumo> resumos = restauranteRepositorio.listarTodos().stream()
                .map(ListarRestaurantesInteractor::resumir)
                .toList();
        return new ListarRestaurantesSaida(resumos);
    }

    private static RestauranteResumo resumir(Restaurante restaurante) {
        // o número do prato é a posição no cardápio, começando em 1 (o mesmo que Restaurante.prato(numero) usa)
        List<Prato> cardapio = new ArrayList<>();
        for (int i = 0; i < restaurante.cardapio().size(); i++) {
            ItemCardapio item = restaurante.cardapio().get(i);
            cardapio.add(new Prato(i + 1, item.nome(), item.preco()));
        }
        return new RestauranteResumo(restaurante.id(), restaurante.nome(), restaurante.aberto(),
                restaurante.pedidoMinimo(), restaurante.taxaDeEntrega(), cardapio);
    }
}
