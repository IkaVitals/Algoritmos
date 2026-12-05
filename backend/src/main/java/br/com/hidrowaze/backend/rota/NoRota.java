package br.com.hidrowaze.backend.rota;

import java.util.List;

/**
 * Ponto da rota devolvido pela API, com coordenadas para exibição em mapa.
 *
 * @param id        id do nó
 * @param longitude longitude em graus decimais
 * @param latitude  latitude em graus decimais
 */
public record NoRota(String id, double longitude, double latitude) {
}
