# 2. Classes de um caso de uso: Cancelar pedido

As classes do caso de uso **Cancelar pedido** (Dupla C), separadas por camada. Os outros dois casos
de uso seguem exatamente o mesmo formato.

```mermaid
classDiagram
    direction LR

    namespace infrastructure {
        class MenuTerminal {
            -cancelarPedido(Scanner)
        }
        class DeliveryApplication {
            +main(String[])$
        }
    }

    namespace adapters {
        class CancelarPedidoController {
            -casoDeUso: CancelarPedido
            -presenter: CancelarPedidoPresenter
            +executar(CancelarPedidoEntrada) String
        }
        class CancelarPedidoPresenter {
            +apresentar(CancelarPedidoSaida) String
            +apresentarErro(String) String
        }
        class PedidoRepositorioEmMemoria {
            -pedidos: Map~String, Pedido~
            +salvar(Pedido)
            +buscarPorId(String) Optional~Pedido~
        }
    }

    namespace application {
        class CancelarPedido {
            <<interface>>
            +executar(CancelarPedidoEntrada) CancelarPedidoSaida
        }
        class CancelarPedidoInteractor {
            -pedidoRepositorio: PedidoRepositorio
            +executar(CancelarPedidoEntrada) CancelarPedidoSaida
        }
        class CancelarPedidoEntrada {
            <<record>>
            +pedidoId: String
        }
        class CancelarPedidoSaida {
            <<record>>
            +pedidoId: String
            +status: String
        }
        class PedidoRepositorio {
            <<interface>>
            +salvar(Pedido)
            +buscarPorId(String) Optional~Pedido~
        }
    }

    namespace domain {
        class Pedido {
            -id: String
            -itens: List~ItemPedido~
            -status: StatusPedido
            +cancelar()
            +status() StatusPedido
        }
        class StatusPedido {
            <<enumeration>>
            RECEBIDO
            EM_PREPARO
            SAIU_PARA_ENTREGA
            ENTREGUE
            CANCELADO
        }
        class RegraDeNegocioException
    }

    MenuTerminal --> CancelarPedidoController : chama
    DeliveryApplication ..> CancelarPedidoInteractor : cria e injeta
    CancelarPedidoController --> CancelarPedido : usa
    CancelarPedidoController --> CancelarPedidoPresenter : usa
    CancelarPedidoInteractor ..|> CancelarPedido : implementa
    CancelarPedidoInteractor --> PedidoRepositorio : usa
    PedidoRepositorioEmMemoria ..|> PedidoRepositorio : implementa
    CancelarPedidoInteractor ..> CancelarPedidoEntrada
    CancelarPedidoInteractor ..> CancelarPedidoSaida
    CancelarPedidoInteractor --> Pedido : pede para cancelar
    Pedido --> StatusPedido
    Pedido ..> RegraDeNegocioException : lança
```

Pontos para destacar na apresentação:

- O **controller** conhece só a interface `CancelarPedido`, não o `Interactor`.
- O **interactor** conhece só a interface `PedidoRepositorio`, não a versão em memória.
- A **regra** "só cancela antes de SAIU_PARA_ENTREGA" está em `Pedido.cancelar()`, no domínio.
- Quem liga as peças concretas é o `DeliveryApplication`, na camada mais externa.
