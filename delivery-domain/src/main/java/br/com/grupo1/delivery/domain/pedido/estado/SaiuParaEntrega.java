package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.pedido.StatusPedido;

/** Com o entregador: só pode ser entregue. Cancelar não pode mais. */
public class SaiuParaEntrega extends EstadoPedido {

    @Override
    public StatusPedido status() {
        return StatusPedido.SAIU_PARA_ENTREGA;
    }

    @Override
    public EstadoPedido avancar() {
        return new Entregue();
    }
}
