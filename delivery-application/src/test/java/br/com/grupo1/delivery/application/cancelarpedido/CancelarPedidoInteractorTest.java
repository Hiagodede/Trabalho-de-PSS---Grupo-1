package br.com.grupo1.delivery.application.cancelarpedido;

import br.com.grupo1.delivery.application.repositorio.PedidoRepositorio;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.ItemPedido;
import br.com.grupo1.delivery.domain.pedido.Pedido;
import br.com.grupo1.delivery.domain.pedido.StatusPedido;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testes do caso de uso Cancelar pedido. Dupla C. */
class CancelarPedidoInteractorTest {

    /** Repositório falso só para o teste: o caso de uso não sabe a diferença. */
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

    private final PedidoRepositorioFake repositorio = new PedidoRepositorioFake();
    private final CancelarPedido casoDeUso = new CancelarPedidoInteractor(repositorio);

    @Test
    void cancelaESalva() {
        // prepara
        List<ItemPedido> itens = List.of(new ItemPedido("Pizza do Chefe", 1, new BigDecimal("45.00")));
        repositorio.salvar(new Pedido("pedido-1", "restaurante-1", itens, new BigDecimal("8.00")));
        // executa
        CancelarPedidoSaida saida = casoDeUso.executar(new CancelarPedidoEntrada("pedido-1"));
        // confere: a saída e o que ficou salvo
        assertEquals("pedido-1", saida.pedidoId());
        assertEquals("CANCELADO", saida.status());
        assertEquals(StatusPedido.CANCELADO, repositorio.buscarPorId("pedido-1").orElseThrow().status());
    }

    @Test
    void recusaPedidoInexistente() {
        // executa e confere: pedido que não existe tem que dar erro
        assertThrows(RegraDeNegocioException.class,
                () -> casoDeUso.executar(new CancelarPedidoEntrada("nao-existe")));
    }
}
