package br.com.grupo1.delivery.application.fazerpedido;

import br.com.grupo1.delivery.application.repositorio.PedidoRepositorio;
import br.com.grupo1.delivery.application.repositorio.RestauranteRepositorio;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.Pedido;
import br.com.grupo1.delivery.domain.pedido.StatusPedido;
import br.com.grupo1.delivery.domain.restaurante.ItemCardapio;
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

        @Override
        public String proximoId() {
            return String.valueOf(pedidos.size() + 1);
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

        @Override
        public List<Restaurante> listarTodos() {
            return List.copyOf(restaurantes.values());
        }
    }

    private final PedidoRepositorioFake pedidos = new PedidoRepositorioFake();
    private final RestauranteRepositorioFake restaurantes = new RestauranteRepositorioFake();
    private final FazerPedido casoDeUso = new FazerPedidoInteractor(pedidos, restaurantes);

    FazerPedidoInteractorTest() {
        // aberto, pedido mínimo R$ 30, taxa R$ 8; prato 1 = Pizza R$ 25, prato 2 = Refrigerante R$ 20
        restaurantes.adicionar(new Restaurante("pizzaria", "Pizzaria", true,
                new BigDecimal("30.00"), new BigDecimal("8.00"),
                List.of(new ItemCardapio("Pizza", new BigDecimal("25.00")),
                        new ItemCardapio("Refrigerante", new BigDecimal("20.00")))));
        restaurantes.adicionar(new Restaurante("hamburgueria", "Hamburgueria", false,
                new BigDecimal("20.00"), new BigDecimal("5.00"),
                List.of(new ItemCardapio("Hambúrguer", new BigDecimal("25.00")))));
    }

    private static FazerPedidoEntrada.Item item(int numeroDoPrato, int quantidade) {
        return new FazerPedidoEntrada.Item(numeroDoPrato, quantidade);
    }

    @Test
    void criaPedidoESalvaNoRepositorio() {
        // executa: 2 x Pizza (R$ 25 no cardápio) = 50 de itens + 8 de taxa
        FazerPedidoSaida saida = casoDeUso.executar(
                new FazerPedidoEntrada("pizzaria", List.of(item(1, 2))));
        // confere: a saída e o que ficou salvo
        assertEquals("1", saida.pedidoId()); // primeiro pedido ganha o número 1
        assertEquals(new BigDecimal("58.00"), saida.total());
        assertEquals("RECEBIDO", saida.status());
        Pedido salvo = pedidos.buscarPorId(saida.pedidoId()).orElseThrow();
        assertEquals("pizzaria", salvo.restauranteId());
        assertEquals(StatusPedido.RECEBIDO, salvo.status());
        // nome e preço vieram do cardápio
        assertEquals("Pizza", salvo.itens().get(0).nomeDoPrato());
        assertEquals(new BigDecimal("25.00"), salvo.itens().get(0).precoUnitario());
    }

    @Test
    void recusaRestauranteFechado() {
        RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("hamburgueria", List.of(item(1, 2)))));
        assertEquals("O restaurante Hamburgueria está fechado.", erro.getMessage());
    }

    @Test
    void recusaPedidoAbaixoDoMinimo() {
        // 1 x Refrigerante = 20, abaixo do mínimo de 30
        assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("pizzaria", List.of(item(2, 1)))));
    }

    @Test
    void recusaRestauranteInexistente() {
        assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("nao-existe", List.of(item(1, 2)))));
    }

    @Test
    void recusaPratoForaDoCardapio() {
        assertThrows(RegraDeNegocioException.class, () -> casoDeUso.executar(
                new FazerPedidoEntrada("pizzaria", List.of(item(9, 1)))));
    }
}
