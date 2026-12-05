package br.com.hidrowaze.backend.grafo;

/**
 * Nó (vértice) da rede hidrográfica.
 *
 * @param id        identificador do nó (noorigem/nodestino do BHO6)
 * @param longitude longitude em graus decimais
 * @param latitude  latitude em graus decimais
 */
public record No(String id, double longitude, double latitude) {
}
