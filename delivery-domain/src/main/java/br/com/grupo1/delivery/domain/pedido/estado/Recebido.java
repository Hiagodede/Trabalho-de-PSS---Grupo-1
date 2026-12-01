package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.pedido.StatusPedido;

/** Pedido acabou de chegar: pode ir para o preparo ou ser cancelado. */
public class Recebido extends EstadoPedido {

    @Override
    public StatusPedido status() {
        return StatusPedido.RECEBIDO;
    }

    @Override
    public EstadoPedido avancar() {
        return new EmPreparo();
    }

    @Override
    public EstadoPedido cancelar() {
        return new Cancelado();
    }
}
