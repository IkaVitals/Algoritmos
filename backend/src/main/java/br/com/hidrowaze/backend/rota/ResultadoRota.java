package br.com.hidrowaze.backend.rota;

import java.util.List;

/**
 * Resultado de uma busca de rota.
 *
 * @param algoritmo            nome do algoritmo usado ("A*" ou "Dijkstra")
 * @param origem               id do nó de origem
 * @param destino              id do nó de destino
 * @param distanciaKm          distância total percorrida em km
 * @param nosExpandidos        quantidade de nós expandidos durante a busca
 * @param tempoMs              tempo de execução em milissegundos
 * @param caminho              sequência completa de nós da origem ao destino
 * @param arcos                fids dos trechos percorridos (na ordem do caminho)
 * @param caminhoSimplificado  geometria simplificada (Douglas-Peucker) para o mapa
 */
public record ResultadoRota(
        String algoritmo,
        String origem,
        String destino,
        double distanciaKm,
        int nosExpandidos,
        long tempoMs,
        List<NoRota> caminho,
        List<Long> arcos,
        List<NoRota> caminhoSimplificado
) {
}
