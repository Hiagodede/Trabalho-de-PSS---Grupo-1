package br.com.grupo1.delivery.adapters.cancelarpedido;

import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoSaida;

/** Transforma a saída do caso de uso no texto mostrado ao usuário. Dupla C. */
public class CancelarPedidoPresenter {

    public String apresentar(CancelarPedidoSaida saida) {
        return "Pedido " + saida.pedidoId() + " cancelado. Status: " + saida.status() + ".";
    }

    public String apresentarErro(String mensagem) {
        return "Não foi possível cancelar. " + mensagem;
    }
}
