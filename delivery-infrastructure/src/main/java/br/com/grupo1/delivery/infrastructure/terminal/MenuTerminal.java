package br.com.grupo1.delivery.infrastructure.terminal;

import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusController;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoController;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoController;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusEntrada;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoEntrada;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoEntrada;

import java.math.BigDecimal;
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

    public MenuTerminal(FazerPedidoController fazerPedido,
                        AtualizarStatusController atualizarStatus,
                        CancelarPedidoController cancelarPedido) {
        this.fazerPedido = fazerPedido;
        this.atualizarStatus = atualizarStatus;
        this.cancelarPedido = cancelarPedido;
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
        System.out.print("Id do restaurante: ");
        String restauranteId = entrada.nextLine().trim();
        List<FazerPedidoEntrada.Item> itens = new ArrayList<>();
        while (true) {
            System.out.print("Nome do prato (Enter para terminar): ");
            String prato = entrada.nextLine().trim();
            if (prato.isEmpty()) {
                break;
            }
            try {
                System.out.print("Quantidade: ");
                int quantidade = Integer.parseInt(entrada.nextLine().trim());
                System.out.print("Preço unitário (ex.: 25.90): ");
                BigDecimal preco = new BigDecimal(entrada.nextLine().trim().replace(',', '.'));
                itens.add(new FazerPedidoEntrada.Item(prato, quantidade, preco));
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido, item ignorado.");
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
