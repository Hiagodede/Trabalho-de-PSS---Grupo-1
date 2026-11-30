package br.com.grupo1.delivery.application.fazerpedido;

import br.com.grupo1.delivery.application.repositorio.PedidoRepositorio;
import br.com.grupo1.delivery.application.repositorio.RestauranteRepositorio;
import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import br.com.grupo1.delivery.domain.pedido.ItemPedido;
import br.com.grupo1.delivery.domain.pedido.Pedido;
import br.com.grupo1.delivery.domain.restaurante.ItemCardapio;
import br.com.grupo1.delivery.domain.restaurante.Restaurante;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Implementação do caso de uso. Dupla A. */
public class FazerPedidoInteractor implements FazerPedido {

    private final PedidoRepositorio pedidoRepositorio;
    private final RestauranteRepositorio restauranteRepositorio;

    public FazerPedidoInteractor(PedidoRepositorio pedidoRepositorio, RestauranteRepositorio restauranteRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.restauranteRepositorio = restauranteRepositorio;
    }

    @Override
    public FazerPedidoSaida executar(FazerPedidoEntrada entrada) {
        // 1. busca o restaurante pela interface
        Restaurante restaurante = restauranteRepositorio.buscarPorId(entrada.restauranteId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Restaurante " + entrada.restauranteId() + " não encontrado."));

        // 2. restaurante fechado não aceita pedido (antes de olhar os pratos)
        if (!restaurante.aberto()) {
            throw new RegraDeNegocioException("O restaurante " + restaurante.nome() + " está fechado.");
        }

        // 3. monta os itens com nome e preço do cardápio do restaurante (ItemPedido valida a quantidade)
        if (entrada.itens() == null || entrada.itens().isEmpty()) {
            throw new RegraDeNegocioException("O pedido precisa ter pelo menos um item.");
        }
        List<ItemPedido> itens = entrada.itens().stream()
                .map(item -> {
                    ItemCardapio prato = restaurante.prato(item.numeroDoPrato());
                    return new ItemPedido(prato.nome(), item.quantidade(), prato.preco());
                })
                .toList();

        // 4. o pedido precisa atingir o mínimo do restaurante
        BigDecimal valorDosItens = itens.stream()
                .map(ItemPedido::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!restaurante.aceitaPedidoDe(valorDosItens)) {
            throw new RegraDeNegocioException("O pedido mínimo do restaurante " + restaurante.nome()
                    + " é R$ " + restaurante.pedidoMinimo() + ".");
        }

        // 5. cria o pedido (começa como RECEBIDO), salva e devolve a saída
        String pedidoId = UUID.randomUUID().toString().substring(0, 8);
        Pedido pedido = new Pedido(pedidoId, restaurante.id(), itens, restaurante.taxaDeEntrega());
        pedidoRepositorio.salvar(pedido);
        return new FazerPedidoSaida(pedido.id(), pedido.total(), pedido.status().name());
    }
}
