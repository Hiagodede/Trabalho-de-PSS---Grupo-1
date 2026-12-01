package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.pedido.StatusPedido;

/** Pedido cancelado: não avança nem cancela de novo. */
public class Cancelado extends EstadoPedido {

    @Override
    public StatusPedido status() {
        return StatusPedido.CANCELADO;
    }
}
