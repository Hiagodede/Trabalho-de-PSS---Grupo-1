package br.com.grupo1.delivery.application.fazerpedido;

import br.com.grupo1.delivery.application.repositorio.PedidoRepositorio;
import br.com.grupo1.delivery.application.repositorio.RestauranteRepositorio;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.Pedido;
import br.com.grupo1.delivery.domain.pedido.StatusPedido;
import br.com.grupo1.delivery.domain.restaurante.Restaurante;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testes do caso de uso Fazer pedido. Dupla A. */
class FazerPedidoInteractorTest {

    /** Repositórios falsos só para o teste: o caso de uso não sabe a diferença. */
    private static class PedidoRepositorioFake implements PedidoRepositorio {
        private final Map<String, Pedido> pedidos = new HashMap<>();

        @Override
        public void salvar(Pedido pedido) {
            pedidos.put(pedido.id(), pedido);
        }

        @Override
        public Optional<Pedido> buscarPorId(String id) {
            return Optional.ofNullable(pedidos.get(id));
        }
    }

    private static class RestauranteRepositorioFake implements RestauranteRepositorio {
        private final Map<String, Restaurante> restaurantes = new HashMap<>();

        void adicionar(Restaurante restaurante) {
            restaurantes.put(restaurante.id(), restaurante);
        }

        @Override
        public Optional<Restaurante> buscarPorId(String id) {
            return Optional.ofNullable(restaurantes.get(id));
        }
    }

    private final PedidoRepositorioFake pedidos = new PedidoRepositorioFake();
    private final RestauranteRepositorioFake restaurantes = new RestauranteRepositorioFake();
    private final FazerPedido casoDeUso = new FazerPedidoInteractor(pedidos, restaurantes);

    FazerPedidoInteractorTest() {
        // aberto, pedido mínimo R$ 30, taxa R$ 8
        restaurantes.adicionar(new Restaurante("pizzaria", "Pizzaria", true,
                new BigDecimal("30.00"), new BigDecimal("8.00")));
        restaurantes.adicionar(new Restaurante("hamburgueria", "Hamburgueria", false,
                new BigDecimal("20.00"), new BigDecimal("5.00")));
    }

    private static FazerPedidoEntrada.Item item(String prato, int quantidade, String preco) {
        return new FazerPedidoEntrada.Item(prato, quantidade, new BigDecimal(preco));
    }

    @Test
    void criaPedidoESalvaNoRepositorio() {
        // executa: 2 x 25 = 50 de itens + 8 de taxa
        FazerPedidoSaida saida = casoDeUso.executar(
                new FazerPedidoEntrada("pizzaria", List.of(item("Pizza", 2, "25.00"))));
        // confere: a saída e o que ficou salvo
        assertEquals(new BigDecimal("58.00"), saida.total());
        assertEquals("RECEBIDO", saida.status());
        Pedido salvo = pedidos.buscarPorId(saida.pedidoId()).orElseThrow();
        assertEquals("pizzaria", salvo.restauranteId());
        assertEquals(StatusPedido.RECEBIDO, salvo.status());
    }

    @Test
    void recusaRestauranteFechado() {
        assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("hamburgueria", List.of(item("Hambúrguer", 2, "25.00")))));
    }

    @Test
    void recusaPedidoAbaixoDoMinimo() {
        // 1 x 20 = 20, abaixo do mínimo de 30
        assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("pizzaria", List.of(item("Refrigerante", 1, "20.00")))));
    }

    @Test
    void recusaRestauranteInexistente() {
        assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("nao-existe", List.of(item("Pizza", 1, "50.00")))));
    }
}
