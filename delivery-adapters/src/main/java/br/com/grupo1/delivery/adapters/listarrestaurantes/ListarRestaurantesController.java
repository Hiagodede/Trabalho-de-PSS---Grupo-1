package br.com.grupo1.delivery.adapters.listarrestaurantes;

import br.com.grupo1.delivery.application.listarrestaurantes.ListarRestaurantes;

/** Chama o caso de uso de consulta e passa a saída para o presenter. Sem regra de negócio. */
public class ListarRestaurantesController {

    private final ListarRestaurantes casoDeUso;
    private final ListarRestaurantesPresenter presenter;

    public ListarRestaurantesController(ListarRestaurantes casoDeUso, ListarRestaurantesPresenter presenter) {
        this.casoDeUso = casoDeUso;
        this.presenter = presenter;
    }

    public String executar() {
        return presenter.apresentar(casoDeUso.executar());
    }
}
