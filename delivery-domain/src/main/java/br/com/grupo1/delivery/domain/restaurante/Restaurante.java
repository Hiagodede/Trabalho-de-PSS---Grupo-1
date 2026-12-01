package br.com.grupo1.delivery.domain.restaurante;

import br.com.grupo1.delivery.domain.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Restaurante. Era record, passou a ser classe (igual o Pedido) porque ele abre e fecha,
 * ou seja, muda de estado. Mudança feita pela Dupla C.
 */
public class Restaurante {

    private final String id;
    private final String nome;
    private boolean aberto;
    private final BigDecimal pedidoMinimo;
    private final BigDecimal taxaDeEntrega;
    private final List<ItemCardapio> cardapio;

    public Restaurante(String id, String nome, boolean aberto, BigDecimal pedidoMinimo, BigDecimal taxaDeEntrega,
                       List<ItemCardapio> cardapio) {
        this.id = id;
        this.nome = nome;
        this.aberto = aberto;
        this.pedidoMinimo = pedidoMinimo;
        this.taxaDeEntrega = taxaDeEntrega;
        this.cardapio = List.copyOf(cardapio);
    }

    // ---------- Regras ----------
    // aberto e com valor >= pedido mínimo
    public boolean aceitaPedidoDe(BigDecimal valorDosItens) {
        return aberto && valorDosItens.compareTo(pedidoMinimo) >= 0;
    }

    /** Busca o prato pelo número mostrado no cardápio (começa em 1). */
    public ItemCardapio prato(int numero) {
        if (numero < 1 || numero > cardapio.size()) {
            throw new RegraDeNegocioException("O prato " + numero + " não existe no cardápio de " + nome + ".");
        }
        return cardapio.get(numero - 1);
    }

    public void abrir() {
        if (aberto) {
            throw new RegraDeNegocioException("O restaurante " + nome + " já está aberto.");
        }
        aberto = true;
    }

    public void fechar() {
        if (!aberto) {
            throw new RegraDeNegocioException("O restaurante " + nome + " já está fechado.");
        }
        aberto = false;
    }

    // ---------- Leitura ----------
    // deixamos os mesmos nomes de quando era record, assim o resto do código não quebrou
    public String id() {
        return id;
    }

    public String nome() {
        return nome;
    }

    public boolean aberto() {
        return aberto;
    }

    public BigDecimal pedidoMinimo() {
        return pedidoMinimo;
    }

    public BigDecimal taxaDeEntrega() {
        return taxaDeEntrega;
    }

    public List<ItemCardapio> cardapio() {
        return cardapio;
    }

    // dois restaurantes são o mesmo se tiverem o mesmo id
    @Override
    public boolean equals(Object outro) {
        return this == outro || (outro instanceof Restaurante r && id.equals(r.id));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
