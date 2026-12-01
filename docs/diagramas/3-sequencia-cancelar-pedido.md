# 3. Sequência de uma requisição: Cancelar pedido

O caminho de uma requisição de cima a baixo pelas camadas, e a resposta voltando.

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    box rgb(227,242,253) infrastructure
        participant M as MenuTerminal
    end
    box rgb(232,245,233) adapters
        participant C as CancelarPedidoController
        participant P as CancelarPedidoPresenter
        participant R as PedidoRepositorioEmMemoria
    end
    box rgb(255,243,224) application
        participant I as CancelarPedidoInteractor
    end
    box rgb(252,228,236) domain
        participant D as Pedido
    end

    U->>M: opção 3 + id do pedido
    M->>C: executar(CancelarPedidoEntrada)
    C->>I: executar(entrada)
    Note over C,I: o controller só conhece a interface CancelarPedido
    I->>R: buscarPorId(pedidoId)
    Note over I,R: o interactor só conhece a interface PedidoRepositorio
    R-->>I: Optional<Pedido>

    alt pedido não existe
        I-->>C: RegraDeNegocioException("não encontrado")
        C->>P: apresentarErro(mensagem)
        P-->>C: "Não foi possível cancelar. ..."
    else pedido existe
        I->>D: cancelar()
        alt status é RECEBIDO ou EM_PREPARO
            D-->>I: status = CANCELADO
            I->>R: salvar(pedido)
            I-->>C: CancelarPedidoSaida(id, "CANCELADO")
            C->>P: apresentar(saida)
            P-->>C: "Pedido p1 cancelado. Status: CANCELADO."
        else já saiu para entrega ou foi entregue
            D-->>I: RegraDeNegocioException
            I-->>C: RegraDeNegocioException
            C->>P: apresentarErro(mensagem)
            P-->>C: "Não foi possível cancelar. ..."
        end
    end

    C-->>M: texto
    M-->>U: imprime no terminal
```
