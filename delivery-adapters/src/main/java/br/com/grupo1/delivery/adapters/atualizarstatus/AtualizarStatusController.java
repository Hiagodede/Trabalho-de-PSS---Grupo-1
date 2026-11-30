package br.com.grupo1.delivery.adapters.atualizarstatus;

import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatus;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusEntrada;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusSaida;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;

/** Recebe o pedido do usuário, monta a entrada e chama o caso de uso. Sem regra de negócio. Dupla B. */
public class AtualizarStatusController {

    private final AtualizarStatus casoDeUso;
    private final AtualizarStatusPresenter presenter;

    public AtualizarStatusController(AtualizarStatus casoDeUso, AtualizarStatusPresenter presenter) {
        this.casoDeUso = casoDeUso;
        this.presenter = presenter;
    }

    public String executar(AtualizarStatusEntrada entrada) {
        try {
            AtualizarStatusSaida saida = casoDeUso.executar(entrada);
            return presenter.apresentar(saida);
        } catch (RegraDeNegocioException e) {
            // pedido não existe, já foi entregue ou foi cancelado
            return presenter.apresentarErro(e.getMessage());
        }
    }
}
