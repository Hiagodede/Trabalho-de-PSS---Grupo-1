package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.StatusPedido;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testes do State: cada estado sabe para onde vai. */
class EstadoPedidoTest {

    @Test
    void caminhoNormalAteEntregue() {
        EstadoPedido estado = new Recebido();
        estado = estado.avancar();
        assertEquals(StatusPedido.EM_PREPARO, estado.status());
        estado = estado.avancar();
        assertEquals(StatusPedido.SAIU_PARA_ENTREGA, estado.status());
        estado = estado.avancar();
        assertEquals(StatusPedido.ENTREGUE, estado.status());
    }

    @Test
    void soRecebidoEEmPreparoPodemCancelar() {
        assertEquals(StatusPedido.CANCELADO, new Recebido().cancelar().status());
        assertEquals(StatusPedido.CANCELADO, new EmPreparo().cancelar().status());
        assertThrows(RegraDeNegocioException.class, () -> new SaiuParaEntrega().cancelar());
        assertThrows(RegraDeNegocioException.class, () -> new Entregue().cancelar());
        assertThrows(RegraDeNegocioException.class, () -> new Cancelado().cancelar());
    }

    @Test
    void entregueECanceladoNaoAvancam() {
        assertThrows(RegraDeNegocioException.class, () -> new Entregue().avancar());
        assertThrows(RegraDeNegocioException.class, () -> new Cancelado().avancar());
    }
}
