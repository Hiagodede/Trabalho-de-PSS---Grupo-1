package br.com.grupo1.delivery.infrastructure;

import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusController;
import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusPresenter;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoController;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoPresenter;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoController;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoPresenter;
import br.com.grupo1.delivery.adapters.listarrestaurantes.ListarRestaurantesController;
import br.com.grupo1.delivery.adapters.listarrestaurantes.ListarRestaurantesPresenter;
import br.com.grupo1.delivery.adapters.repositorio.PedidoRepositorioEmMemoria;
import br.com.grupo1.delivery.adapters.repositorio.RestauranteRepositorioEmMemoria;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusInteractor;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoInteractor;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoInteractor;
import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantesInteractor;
import br.com.grupo1.delivery.domain.frete.FreteGratisAcimaDe;
import br.com.grupo1.delivery.domain.restaurante.ItemCardapio;
import br.com.grupo1.delivery.domain.restaurante.Restaurante;
import br.com.grupo1.delivery.infrastructure.swing.JanelaDelivery;
import br.com.grupo1.delivery.infrastructure.terminal.MenuTerminal;

import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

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
        ListarRestaurantesController listarRestaurantes = new ListarRestaurantesController(
                new ListarRestaurantesInteractor(restaurantes), new ListarRestaurantesPresenter());

        // 4. tela: abre a janela Swing; com --terminal abre o menu antigo
        //    (as duas chamam os mesmos controllers)
        boolean usarTerminal = Arrays.asList(args).contains("--terminal") || GraphicsEnvironment.isHeadless();
        if (usarTerminal) {
            new MenuTerminal(fazerPedido, atualizarStatus, cancelarPedido, listarRestaurantes).iniciar();
        } else {
            new JanelaDelivery(fazerPedido, atualizarStatus, cancelarPedido, listarRestaurantes).iniciar();
        }
    }

    /**
     * Dados de exemplo para a demonstração (ainda não há cadastro de restaurantes).
     * Todos seguem a regra do contrato (grátis acima de R$ 100). Para testar outra regra de frete,
     * troque por exemplo por new FreteFixo(new BigDecimal("10.00")).
     */
    private static void cadastrarRestaurantesDeExemplo(RestauranteRepositorioEmMemoria restaurantes) {
        restaurantes.adicionar(new Restaurante("1", "Pizzaria do Chefe", true,
                new BigDecimal("30.00"), FreteGratisAcimaDe.regraDoContrato(new BigDecimal("8.00")), List.of(
                        new ItemCardapio("Pizza Calabresa", new BigDecimal("45.00")),
                        new ItemCardapio("Pizza Margherita", new BigDecimal("42.00")),
                        new ItemCardapio("Refrigerante 2L", new BigDecimal("12.00")))));
        restaurantes.adicionar(new Restaurante("2", "Sushi da Praça", true,
                new BigDecimal("50.00"), FreteGratisAcimaDe.regraDoContrato(new BigDecimal("10.00")), List.of(
                        new ItemCardapio("Combo 20 peças", new BigDecimal("65.00")),
                        new ItemCardapio("Temaki de Salmão", new BigDecimal("28.00")),
                        new ItemCardapio("Missoshiru", new BigDecimal("9.00")))));
        restaurantes.adicionar(new Restaurante("3", "Hamburgueria 24h", false,
                new BigDecimal("20.00"), FreteGratisAcimaDe.regraDoContrato(new BigDecimal("5.00")), List.of(
                        new ItemCardapio("X-Burguer", new BigDecimal("25.00")),
                        new ItemCardapio("Batata Frita", new BigDecimal("15.00")))));
    }
}
