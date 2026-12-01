# 1. Camadas da Clean Architecture

Cada camada é um módulo Maven. As setas mostram quem **depende** de quem: sempre de fora para dentro.
O domínio não conhece ninguém; o `RegraDeDependenciaTest` faz o build falhar se alguém importar na
direção errada.

```mermaid
flowchart TB
    subgraph INFRA["delivery-infrastructure · Frameworks e drivers"]
        direction LR
        main["DeliveryApplication<br/>(main: monta tudo)"]
        menu["MenuTerminal"]
    end

    subgraph ADAPT["delivery-adapters · Adaptadores de interface"]
        direction LR
        ctrl["Controllers"]
        pres["Presenters"]
        repoMem["PedidoRepositorioEmMemoria<br/>RestauranteRepositorioEmMemoria"]
    end

    subgraph APP["delivery-application · Casos de uso"]
        direction LR
        uc["FazerPedido · AtualizarStatus · CancelarPedido<br/>(interface + Interactor + Entrada/Saída)"]
        portas["PedidoRepositorio<br/>RestauranteRepositorio<br/>(interfaces)"]
    end

    subgraph DOM["delivery-domain · Entidades"]
        direction LR
        ent["Pedido · ItemPedido · StatusPedido<br/>Restaurante · RegraDeNegocioException"]
    end

    INFRA ==> ADAPT
    ADAPT ==> APP
    APP ==> DOM

    repoMem -. implementa .-> portas

    classDef infra fill:#e3f2fd,stroke:#1565c0,color:#0d47a1
    classDef adapt fill:#e8f5e9,stroke:#2e7d32,color:#1b5e20
    classDef app fill:#fff3e0,stroke:#ef6c00,color:#e65100
    classDef dom fill:#fce4ec,stroke:#c2185b,color:#880e4f
    class main,menu infra
    class ctrl,pres,repoMem adapt
    class uc,portas app
    class ent dom
```

**Inversão de dependência:** o caso de uso precisa salvar pedidos, mas não pode depender do banco.
Então ele *declara* a interface `PedidoRepositorio` e a camada de fora a *implementa*
(`PedidoRepositorioEmMemoria`). Trocar memória por H2 não muda nenhuma linha do domínio nem dos
casos de uso.
