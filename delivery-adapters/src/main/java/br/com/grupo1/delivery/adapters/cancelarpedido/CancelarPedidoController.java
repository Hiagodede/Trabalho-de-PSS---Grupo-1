package br.com.grupo1.delivery.adapters.cancelarpedido;

import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedido;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoEntrada;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoSaida;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;

/** Recebe o pedido do usuário, monta a entrada e chama o caso de uso. Sem regra de negócio. Dupla C. */
public class CancelarPedidoController {

    private final CancelarPedido casoDeUso;
    private final CancelarPedidoPresenter presenter;

    public CancelarPedidoController(CancelarPedido casoDeUso, CancelarPedidoPresenter presenter) {
        this.casoDeUso = casoDeUso;
        this.presenter = presenter;
    }

    public String executar(CancelarPedidoEntrada entrada) {
        try {
            CancelarPedidoSaida saida = casoDeUso.executar(entrada);
            return presenter.apresentar(saida);
        } catch (RegraDeNegocioException e) {
            return presenter.apresentarErro(e.getMessage());
        }
    }
}
