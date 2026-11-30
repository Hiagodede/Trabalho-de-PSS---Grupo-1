package br.com.grupo1.delivery.infrastructure.terminal;

import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusController;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoController;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoController;
import br.com.grupo1.delivery.adapters.listarrestaurantes.ListarRestaurantesController;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusEntrada;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoEntrada;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoEntrada;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Menu do terminal: lê o que o usuário digita e chama o controller certo.
 * Cada dupla escreve a opção do seu caso de uso.
 */
public class MenuTerminal {

    private final FazerPedidoController fazerPedido;
    private final AtualizarStatusController atualizarStatus;
    private final CancelarPedidoController cancelarPedido;
    private final ListarRestaurantesController listarRestaurantes;

    public MenuTerminal(FazerPedidoController fazerPedido,
                        AtualizarStatusController atualizarStatus,
                        CancelarPedidoController cancelarPedido,
                        ListarRestaurantesController listarRestaurantes) {
        this.fazerPedido = fazerPedido;
        this.atualizarStatus = atualizarStatus;
        this.cancelarPedido = cancelarPedido;
        this.listarRestaurantes = listarRestaurantes;
    }

    public void iniciar() {
        Scanner entrada = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("=== Delivery ===");
            System.out.println("1 - Fazer pedido");
            System.out.println("2 - Atualizar status");
            System.out.println("3 - Cancelar pedido");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            if (!entrada.hasNextLine()) {
                return;
            }
            switch (entrada.nextLine().trim()) {
                case "1" -> fazerPedido(entrada);
                case "2" -> atualizarStatus(entrada);
                case "3" -> cancelarPedido(entrada);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    // ---------- Dupla A: Fazer pedido ----------
    private void fazerPedido(Scanner entrada) {
        System.out.println();
        System.out.print(listarRestaurantes.executar());
        System.out.print("\nId do restaurante (o que está entre colchetes): ");
        String restauranteId = entrada.nextLine().trim().toLowerCase();
        List<FazerPedidoEntrada.Item> itens = new ArrayList<>();
        while (true) {
            System.out.print("Número do prato (Enter para terminar): ");
            String numero = entrada.nextLine().trim();
            if (numero.isEmpty()) {
                break;
            }
            try {
                System.out.print("Quantidade: ");
                int quantidade = Integer.parseInt(entrada.nextLine().trim());
                itens.add(new FazerPedidoEntrada.Item(Integer.parseInt(numero), quantidade));
            } catch (NumberFormatException e) {
                System.out.println("Digite só números. Item ignorado.");
            }
        }
        System.out.println(fazerPedido.executar(new FazerPedidoEntrada(restauranteId, itens)));
    }

    // ---------- Dupla B: Atualizar status ----------
    private void atualizarStatus(Scanner entrada) {
        System.out.print("Id do pedido: ");
        String pedidoId = entrada.nextLine().trim();
        System.out.println(atualizarStatus.executar(new AtualizarStatusEntrada(pedidoId)));
    }

    // ---------- Dupla C: Cancelar pedido ----------
    private void cancelarPedido(Scanner entrada) {
        System.out.print("Id do pedido: ");
        String pedidoId = entrada.nextLine().trim();
        System.out.println(cancelarPedido.executar(new CancelarPedidoEntrada(pedidoId)));
    }
}
