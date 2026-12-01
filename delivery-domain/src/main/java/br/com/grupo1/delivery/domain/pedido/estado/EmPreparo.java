package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.pedido.StatusPedido;

/** Na cozinha: pode sair para entrega ou ainda ser cancelado. */
public class EmPreparo extends EstadoPedido {

    @Override
    public StatusPedido status() {
        return StatusPedido.EM_PREPARO;
    }

    @Override
    public EstadoPedido avancar() {
        return new SaiuParaEntrega();
    }

    @Override
    public EstadoPedido cancelar() {
        return new Cancelado();
    }
}
