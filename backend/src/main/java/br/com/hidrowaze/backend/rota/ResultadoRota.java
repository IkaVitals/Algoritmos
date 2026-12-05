package br.com.hidrowaze.backend.rota;

import java.util.List;

/**
 * Resultado de uma busca de rota.
 *
 * @param algoritmo      nome do algoritmo usado ("A*" ou "Dijkstra")
 * @param origem         id do nó de origem
 * @param destino        id do nó de destino
 * @param distanciaKm    distância total percorrida em km
 * @param nosExpandidos  quantidade de nós expandidos durante a busca
 * @param tempoMs        tempo de execução em milissegundos
 * @param caminho        sequência de nós da origem ao destino
 */
public record ResultadoRota(
        String algoritmo,
        String origem,
        String destino,
        double distanciaKm,
        int nosExpandidos,
        long tempoMs,
        List<NoRota> caminho
) {
}
