package br.com.grupo1.delivery.adapters.atualizarstatus;

import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusSaida;

/** Transforma a saída do caso de uso no texto mostrado ao usuário. Dupla B. */
public class AtualizarStatusPresenter {

    public String apresentar(AtualizarStatusSaida saida) {
        return "Pedido " + saida.pedidoId() + " atualizado. Novo status: " + saida.novoStatus() + ".";
    }

    public String apresentarErro(String mensagem) {
        return "Não foi possível atualizar o status. " + mensagem;
    }
}
