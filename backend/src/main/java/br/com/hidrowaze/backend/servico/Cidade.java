package br.com.hidrowaze.backend.servico;

/**
 * Cidade utilizada como origem ou destino de uma rota.
 *
 * @param nome      nome da cidade
 * @param latitude  latitude em graus decimais
 * @param longitude longitude em graus decimais
 */
public record Cidade(String nome, double latitude, double longitude) {
}
