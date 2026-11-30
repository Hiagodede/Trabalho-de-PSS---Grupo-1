package br.com.grupo1.delivery.adapters.fazerpedido;

import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoSaida;

import java.math.RoundingMode;

/** Transforma a saída do caso de uso no texto mostrado ao usuário. Dupla A. */
public class FazerPedidoPresenter {

    public String apresentar(FazerPedidoSaida saida) {
        return "Pedido " + saida.pedidoId() + " criado. Total: R$ " + saida.total().setScale(2, RoundingMode.HALF_UP)
                + ". Status: " + saida.status() + ".";
    }

    public String apresentarErro(String mensagem) {
        return "Não foi possível fazer o pedido. " + mensagem;
    }
}
