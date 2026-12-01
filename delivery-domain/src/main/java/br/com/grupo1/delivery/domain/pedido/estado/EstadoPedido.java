package br.com.grupo1.delivery.domain.pedido.estado;

import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.StatusPedido;

/**
 * Padrão State: cada status do pedido é uma classe filha desta.
 * Aqui, avançar e cancelar dão erro. Cada estado sobrescreve só o que ele pode fazer.
 */
public abstract class EstadoPedido {

    /** Cada estado diz qual é o seu status. */
    public abstract StatusPedido status();

    public EstadoPedido avancar() {
        throw new RegraDeNegocioException("Não é possivel avançar: o pedido está " + status() + ".");
    }

    public EstadoPedido cancelar() {
        throw new RegraDeNegocioException("Não é possível cancelar: o pedido está " + status() + ".");
    }
}
