package br.com.grupo1.delivery.infrastructure;

import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusController;
import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusPresenter;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoController;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoPresenter;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoController;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoPresenter;
import br.com.grupo1.delivery.adapters.repositorio.PedidoRepositorioEmMemoria;
import br.com.grupo1.delivery.adapters.repositorio.RestauranteRepositorioEmMemoria;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusInteractor;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoInteractor;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoInteractor;
import br.com.grupo1.delivery.domain.restaurante.Restaurante;
import br.com.grupo1.delivery.infrastructure.terminal.MenuTerminal;

import java.math.BigDecimal;

/**
 * Ponto de entrada: cria as implementações e as entrega aos casos de uso e controllers.
 */
public final class DeliveryApplication {

    private DeliveryApplication() {
    }

    public static void main(String[] args) {
        // 1. repositórios (em memória; depois H2)
        PedidoRepositorioEmMemoria pedidos = new PedidoRepositorioEmMemoria();
        RestauranteRepositorioEmMemoria restaurantes = new RestauranteRepositorioEmMemoria();
        cadastrarRestaurantesDeExemplo(restaurantes);

        // 2 e 3. casos de uso, presenters e controllers
        FazerPedidoController fazerPedido = new FazerPedidoController(
                new FazerPedidoInteractor(pedidos, restaurantes), new FazerPedidoPresenter());
        AtualizarStatusController atualizarStatus = new AtualizarStatusController(
                new AtualizarStatusInteractor(pedidos), new AtualizarStatusPresenter());
        CancelarPedidoController cancelarPedido = new CancelarPedidoController(
                new CancelarPedidoInteractor(pedidos), new CancelarPedidoPresenter());

        // 4. menu
        new MenuTerminal(fazerPedido, atualizarStatus, cancelarPedido).iniciar();
    }

    /** Dados de exemplo para a demonstração (ainda não há cadastro de restaurantes). */
    private static void cadastrarRestaurantesDeExemplo(RestauranteRepositorioEmMemoria restaurantes) {
        restaurantes.adicionar(new Restaurante("pizzaria", "Pizzaria do Chefe", true,
                new BigDecimal("30.00"), new BigDecimal("8.00")));
        restaurantes.adicionar(new Restaurante("sushi", "Sushi da Praça", true,
                new BigDecimal("50.00"), new BigDecimal("10.00")));
        restaurantes.adicionar(new Restaurante("hamburgueria", "Hamburgueria 24h", false,
                new BigDecimal("20.00"), new BigDecimal("5.00")));

        System.out.println("Restaurantes disponíveis:");
        System.out.println("  pizzaria     - Pizzaria do Chefe (aberto, mínimo R$ 30,00, taxa R$ 8,00)");
        System.out.println("  sushi        - Sushi da Praça (aberto, mínimo R$ 50,00, taxa R$ 10,00)");
        System.out.println("  hamburgueria - Hamburgueria 24h (fechado)");
    }
}
