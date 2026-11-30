package br.com.grupo1.delivery.application.fazerpedido;

import java.util.List;

/** Dados que chegam ao caso de uso. O cliente escolhe o prato pelo número do cardápio. Dupla A. */
public record FazerPedidoEntrada(String restauranteId, List<Item> itens) {

    public record Item(int numeroDoPrato, int quantidade) {
    }
}
