package br.com.hidrowaze.backend.rota;

import br.com.hidrowaze.backend.geo.Haversine;
import br.com.hidrowaze.backend.grafo.Arco;
import br.com.hidrowaze.backend.grafo.Grafo;
import br.com.hidrowaze.backend.grafo.No;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Algoritmo A* (e Dijkstra como caso particular com heurística nula).
 *
 * <p>Usa exclusivamente {@link java.util.PriorityQueue} e {@link java.util.HashMap}
 * (Java Collections) para a fila de prioridade e os mapas de custo, como no
 * TCC-HidroWaze, que usa {@code heapq} e dicts em Python.</p>
 */
public final class AEstrela {

    private static final String NOME_ASTAR = "A*";
    private static final String NOME_DIJKSTRA = "Dijkstra";

    private AEstrela() {
    }

    public static ResultadoRota astar(Grafo grafo, String origem, String destino) {
        return buscar(grafo, origem, destino, true);
    }

    public static ResultadoRota dijkstra(Grafo grafo, String origem, String destino) {
        return buscar(grafo, origem, destino, false);
    }

    private static ResultadoRota buscar(Grafo grafo, String origem, String destino, boolean usarHeuristica) {
        if (!grafo.contem(origem) || !grafo.contem(destino)) {
            throw new IllegalArgumentException("Origem ou destino ausente no grafo: " + origem + ", " + destino);
        }

        long inicio = System.nanoTime();
        No destinoNo = grafo.no(destino);

        Map<String, Double> gScore = new HashMap<>();
        Map<String, String> veioDe = new HashMap<>();
        Map<String, Long> arcoDe = new HashMap<>();
        PriorityQueue<Entrada> aberto = new PriorityQueue<>(Comparator.comparingDouble(Entrada::f));

        double hInicial = usarHeuristica ? heuristica(grafo.no(origem), destinoNo) : 0.0;
        gScore.put(origem, 0.0);
        aberto.add(new Entrada(origem, hInicial, 0));

        int nosExpandidos = 0;
        long serial = 1;
        boolean encontrado = false;

        while (!aberto.isEmpty()) {
            String atual = aberto.poll().id();
            if (atual.equals(destino)) {
                encontrado = true;
                break;
            }
            nosExpandidos++;

            for (Arco arco : grafo.vizinhos(atual)) {
                double tentativa = gScore.get(atual) + arco.comprimentoKm();
                double atualG = gScore.getOrDefault(arco.destino(), Double.POSITIVE_INFINITY);
                if (tentativa < atualG) {
                    veioDe.put(arco.destino(), atual);
                    arcoDe.put(arco.destino(), arco.fid());
                    gScore.put(arco.destino(), tentativa);
                    double h = usarHeuristica ? heuristica(grafo.no(arco.destino()), destinoNo) : 0.0;
                    aberto.add(new Entrada(arco.destino(), tentativa + h, serial++));
                }
            }
        }

        if (!encontrado) {
            throw new IllegalStateException("Nenhum caminho entre " + origem + " e " + destino);
        }

        List<NoRota> caminho = reconstruirCaminho(grafo, veioDe, origem, destino);
        List<Long> arcos = reconstruirArcos(arcoDe, veioDe, destino);
        long tempoMs = (System.nanoTime() - inicio) / 1_000_000;
        String algoritmo = usarHeuristica ? NOME_ASTAR : NOME_DIJKSTRA;

        return new ResultadoRota(algoritmo, origem, destino, gScore.get(destino), nosExpandidos, tempoMs, caminho, arcos, caminho);
    }

    private static List<Long> reconstruirArcos(Map<String, Long> arcoDe, Map<String, String> veioDe, String destino) {
        List<Long> arcos = new ArrayList<>();
        String atual = destino;
        while (atual != null) {
            Long fid = arcoDe.get(atual);
            if (fid != null) {
                arcos.add(fid);
            }
            atual = veioDe.get(atual);
        }
        Collections.reverse(arcos);
        return arcos;
    }

    private static double heuristica(No atual, No destino) {
        return Haversine.distanciaKm(atual.longitude(), atual.latitude(), destino.longitude(), destino.latitude());
    }

    private static List<NoRota> reconstruirCaminho(Grafo grafo, Map<String, String> veioDe, String origem, String destino) {
        List<String> ids = new ArrayList<>();
        String atual = destino;
        while (atual != null) {
            ids.add(atual);
            atual = veioDe.get(atual);
        }
        Collections.reverse(ids);

        List<NoRota> caminho = new ArrayList<>(ids.size());
        for (String id : ids) {
            No no = grafo.no(id);
            caminho.add(new NoRota(id, no.longitude(), no.latitude()));
        }
        return caminho;
    }

    private record Entrada(String id, double f, long serial) {
    }
}
