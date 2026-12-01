package br.com.grupo1.delivery.domain.pedido;

/**
 * Nome dos status do pedido (o que aparece na tela e nos testes).
 * Quem decide para onde cada status vai são as classes do pacote "estado" (padrão State).
 */
public enum StatusPedido {

    RECEBIDO,
    EM_PREPARO,
    SAIU_PARA_ENTREGA,
    ENTREGUE,
    CANCELADO
}
