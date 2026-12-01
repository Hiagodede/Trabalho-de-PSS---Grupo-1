package br.com.grupo1.delivery.domain.pedido;

import br.com.grupo1.delivery.domain.frete.FreteGratisAcimaDe;
import br.com.grupo1.delivery.domain.frete.PoliticaDeFrete;
import br.com.grupo1.delivery.domain.pedido.estado.EstadoPedido;
import br.com.grupo1.delivery.domain.pedido.estado.Recebido;
import java.math.BigDecimal;
import java.util.List;

public class Pedido {

    private final String id;
    private final String restauranteId;
    private final List<ItemPedido> itens;
    private final PoliticaDeFrete politicaDeFrete; // Strategy: como cobrar o frete
    private EstadoPedido estado;                   // State: em que etapa o pedido está

    public Pedido(String id, String restauranteId, List<ItemPedido> itens, PoliticaDeFrete politicaDeFrete) {
        this.id = id;
        this.restauranteId = restauranteId;
        this.itens = List.copyOf(itens);
        this.politicaDeFrete = politicaDeFrete;
        this.estado = new Recebido(); // todo pedido começa como RECEBIDO
    }

    /** Jeito antigo (só com a taxa): usa a regra do contrato, grátis acima de R$ 100. */
    public Pedido(String id, String restauranteId, List<ItemPedido> itens, BigDecimal taxaDeEntrega) {
        this(id, restauranteId, itens, FreteGratisAcimaDe.regraDoContrato(taxaDeEntrega));
    }

    // ---------- Dupla A: Fazer pedido ----------
    public BigDecimal total() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            soma = soma.add(item.subtotal());
        }
        // quem decide o frete é a política do restaurante
        return soma.add(politicaDeFrete.calcular(soma));
    }

    // ---------- Dupla B: Atualizar status ----------
    public void avancarStatus() {
        estado = estado.avancar(); // o próprio estado sabe qual é o próximo (ou dá erro)
    }

    // ---------- Dupla C: Cancelar pedido ----------
    public void cancelar() {
        estado = estado.cancelar(); // só Recebido e EmPreparo deixam cancelar
    }

    // ---------- Leitura (todas as duplas) ----------
    public String id() {
        return id;
    }

    public String restauranteId() {
        return restauranteId;
    }

    public List<ItemPedido> itens() {
        return itens;
    }

    public PoliticaDeFrete politicaDeFrete() {
        return politicaDeFrete;
    }

    public StatusPedido status() {
        return estado.status();
    }
}
