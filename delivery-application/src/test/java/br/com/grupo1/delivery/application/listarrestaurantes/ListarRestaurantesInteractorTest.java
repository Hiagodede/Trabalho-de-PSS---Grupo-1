package br.com.grupo1.delivery.application.listarrestaurantes;

import br.com.grupo1.delivery.application.repositorio.RestauranteRepositorio;
import br.com.grupo1.delivery.domain.restaurante.ItemCardapio;
import br.com.grupo1.delivery.domain.restaurante.Restaurante;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Testes do caso de uso Listar restaurantes. */
class ListarRestaurantesInteractorTest {

    @Test
    void listaRestaurantesComCardapioNumerado() {
        // prepara: repositório falso com um restaurante de 2 pratos
        Restaurante pizzaria = new Restaurante("pizzaria", "Pizzaria", true,
                new BigDecimal("30.00"), new BigDecimal("8.00"),
                List.of(new ItemCardapio("Pizza", new BigDecimal("45.00")),
                        new ItemCardapio("Refrigerante", new BigDecimal("12.00"))));
        RestauranteRepositorio repositorio = new RestauranteRepositorio() {
            @Override
            public Optional<Restaurante> buscarPorId(String id) {
                return Optional.empty();
            }

            @Override
            public List<Restaurante> listarTodos() {
                return List.of(pizzaria);
            }
        };
        // executa
        ListarRestaurantesSaida saida = new ListarRestaurantesInteractor(repositorio).executar();
        // confere: os números começam em 1, na ordem do cardápio
        ListarRestaurantesSaida.RestauranteResumo resumo = saida.restaurantes().get(0);
        assertEquals("pizzaria", resumo.id());
        assertEquals(2, resumo.cardapio().size());
        assertEquals(new ListarRestaurantesSaida.Prato(2, "Refrigerante", new BigDecimal("12.00")),
                resumo.cardapio().get(1));
    }
}
