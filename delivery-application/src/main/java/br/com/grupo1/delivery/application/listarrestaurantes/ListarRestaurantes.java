package br.com.grupo1.delivery.application.listarrestaurantes;

/** Porta de entrada do caso de uso (o que o controller chama). Só consulta, não altera nada. */
public interface ListarRestaurantes {

    ListarRestaurantesSaida executar();
}
