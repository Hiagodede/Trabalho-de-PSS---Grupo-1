package br.com.grupo1.delivery.application.listarrestaurantes;

import java.math.BigDecimal;
import java.util.List;

/** Dados que o caso de uso devolve: os restaurantes e os cardápios (só os dados, não as entidades). */
public record ListarRestaurantesSaida(List<RestauranteResumo> restaurantes) {

    public record RestauranteResumo(String id, String nome, boolean aberto, BigDecimal pedidoMinimo,
                                    BigDecimal taxaDeEntrega, List<Prato> cardapio) {
    }

    public record Prato(int numero, String nome, BigDecimal preco) {
    }
}
