package br.com.hidrowaze.backend.grafo;

/**
 * Aresta direcionada de um nó para um vizinho, com peso em quilômetros.
 *
 * @param destino        id do nó vizinho
 * @param comprimentoKm  comprimento da aresta em km
 */
public record Arco(String destino, double comprimentoKm) {
}
