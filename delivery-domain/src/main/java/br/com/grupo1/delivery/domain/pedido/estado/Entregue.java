package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.pedido.StatusPedido;

/** Fim do caminho: não avança nem cancela. */
public class Entregue extends EstadoPedido {

    @Override
    public StatusPedido status() {
        return StatusPedido.ENTREGUE;
    }
}
