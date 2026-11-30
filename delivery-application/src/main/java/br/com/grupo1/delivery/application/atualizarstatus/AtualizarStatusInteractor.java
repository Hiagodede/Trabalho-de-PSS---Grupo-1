package br.com.grupo1.delivery.application.atualizarstatus;

import br.com.grupo1.delivery.application.repositorio.PedidoRepositorio;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.Pedido;

/** Implementação do caso de uso. Dupla B. */
public class AtualizarStatusInteractor implements AtualizarStatus {

    private final PedidoRepositorio pedidoRepositorio;

    public AtualizarStatusInteractor(PedidoRepositorio pedidoRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
    }

    @Override
    public AtualizarStatusSaida executar(AtualizarStatusEntrada entrada) {
        // 1. busca o pedido; se não existir, dá erro
        Pedido pedido = pedidoRepositorio.buscarPorId(entrada.pedidoId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Pedido " + entrada.pedidoId() + " não encontrado."));

        // 2. a regra "só avança na ordem, sem pular nem voltar" fica na entidade
        pedido.avancarStatus();

        // 3. salva e devolve o novo status
        pedidoRepositorio.salvar(pedido);
        return new AtualizarStatusSaida(pedido.id(), pedido.status().name());
    }
}
