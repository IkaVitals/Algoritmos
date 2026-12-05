package br.com.hidrowaze.backend.grafo;

import br.com.hidrowaze.backend.geo.Haversine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Grafo não direcionado da rede hidrográfica, indexado por id de nó.
 *
 * <p>Cada trecho do BHO6 é representado como uma aresta bidirecional,
 * permitindo navegação nos dois sentidos (jusante e montante).</p>
 */
public class Grafo {

    private final Map<String, No> nos = new HashMap<>();
    private final Map<String, List<Arco>> adjacencias = new HashMap<>();

    public void adicionarNo(No no) {
        nos.put(no.id(), no);
        adjacencias.computeIfAbsent(no.id(), k -> new ArrayList<>());
    }

    /**
     * Adiciona uma aresta nos dois sentidos.
     */
    public void adicionarAresta(String origem, String destino, double comprimentoKm, long fid) {
        adjacencias.computeIfAbsent(origem, k -> new ArrayList<>()).add(new Arco(destino, comprimentoKm, fid));
        adjacencias.computeIfAbsent(destino, k -> new ArrayList<>()).add(new Arco(origem, comprimentoKm, fid));
    }

    public boolean contem(String id) {
        return nos.containsKey(id);
    }

    public No no(String id) {
        return nos.get(id);
    }

    public List<Arco> vizinhos(String id) {
        return adjacencias.getOrDefault(id, Collections.emptyList());
    }

    public int quantidadeNos() {
        return nos.size();
    }

    public int quantidadeArestas() {
        int total = 0;
        for (List<Arco> lista : adjacencias.values()) {
            total += lista.size();
        }
        return total / 2;
    }

    /**
     * Encontra o nó mais próximo de uma coordenada usando Haversine.
     */
    public String noMaisProximo(double longitude, double latitude) {
        String melhor = null;
        double menorDistancia = Double.POSITIVE_INFINITY;
        for (No no : nos.values()) {
            double d = Haversine.distanciaKm(longitude, latitude, no.longitude(), no.latitude());
            if (d < menorDistancia) {
                menorDistancia = d;
                melhor = no.id();
            }
        }
        return melhor;
    }
}
