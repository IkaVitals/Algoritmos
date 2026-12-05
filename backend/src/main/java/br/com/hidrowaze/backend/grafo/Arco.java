package br.com.hidrowaze.backend.grafo;

/**
 * Aresta direcionada de um nó para um vizinho, com peso em quilômetros.
 *
 * @param destino        id do nó vizinho
 * @param comprimentoKm  comprimento da aresta em km
 * @param fid            identificador do trecho (BHO6) para buscar a geometria
 */
public record Arco(String destino, double comprimentoKm, long fid) {
}
