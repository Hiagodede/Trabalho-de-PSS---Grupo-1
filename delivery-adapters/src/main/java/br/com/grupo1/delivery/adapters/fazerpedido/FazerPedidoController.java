package br.com.grupo1.delivery.adapters.fazerpedido;

import br.com.grupo1.delivery.application.fazerpedido.FazerPedido;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoEntrada;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoSaida;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;

/** Recebe o pedido do usuário, monta a entrada e chama o caso de uso. Sem regra de negócio. Dupla A. */
public class FazerPedidoController {

    private final FazerPedido casoDeUso;
    private final FazerPedidoPresenter presenter;

    public FazerPedidoController(FazerPedido casoDeUso, FazerPedidoPresenter presenter) {
        this.casoDeUso = casoDeUso;
        this.presenter = presenter;
    }

    public String executar(FazerPedidoEntrada entrada) {
        try {
            FazerPedidoSaida saida = casoDeUso.executar(entrada);
            return presenter.apresentar(saida);
        } catch (RegraDeNegocioException e) {
            // restaurante não existe, está fechado, pedido abaixo do mínimo ou item inválido
            return presenter.apresentarErro(e.getMessage());
        }
    }
}
