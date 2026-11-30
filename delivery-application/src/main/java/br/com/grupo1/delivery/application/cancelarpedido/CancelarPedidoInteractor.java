package br.com.grupo1.delivery.application.cancelarpedido;

import br.com.grupo1.delivery.application.repositorio.PedidoRepositorio;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.Pedido;

/** Implementação do caso de uso. Dupla C. */
public class CancelarPedidoInteractor implements CancelarPedido {

    private final PedidoRepositorio pedidoRepositorio;

    public CancelarPedidoInteractor(PedidoRepositorio pedidoRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
    }

    @Override
    public CancelarPedidoSaida executar(CancelarPedidoEntrada entrada) {
        // 1. busca o pedido pela interface (não sabe se é memória, H2...)
        Pedido pedido = pedidoRepositorio.buscarPorId(entrada.pedidoId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Pedido " + entrada.pedidoId() + " não encontrado."));

        // 2. a regra "só cancela antes de sair para entrega" fica na entidade
        pedido.cancelar();

        // 3. salva e devolve só os dados que o controller precisa
        pedidoRepositorio.salvar(pedido);
        return new CancelarPedidoSaida(pedido.id(), pedido.status().name());
    }
}
