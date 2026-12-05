package br.com.hidrowaze.backend.rota;

import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmo Ramer–Douglas–Peucker: simplifica a polilinha da rota mantendo a
 * forma geral, removendo vértices intermediários cuja distância perpendicular
 * ao segmento de referência seja menor que a tolerância.
 *
 * <p>No fluxo canônico do HidroWaze, atua somente após a busca A* / Dijkstra,
 * simplificando a geometria devolvida ao mapa — não interfere no custo real.</p>
 */
public final class DouglasPeucker {

    /** km por grau de longitude no equador. */
    private static final double KM_POR_GRAU_LON = 111.320;
    /** km por grau de latitude (valor médio). */
    private static final double KM_POR_GRAU_LAT = 110.574;

    private DouglasPeucker() {
    }

    /**
     * Simplifica a sequência de pontos mantendo apenas os vértices relevantes.
     *
     * @param pontos       polilinha original (origem -> destino)
     * @param toleranciaKm desvio perpendicular máximo tolerado, em km
     * @return polilinha simplificada (sempre inclui o primeiro e o último ponto)
     */
    public static List<NoRota> simplificar(List<NoRota> pontos, double toleranciaKm) {
        if (pontos.size() <= 2) {
            return new ArrayList<>(pontos);
        }
        boolean[] manter = new boolean[pontos.size()];
        manter[0] = true;
        manter[pontos.size() - 1] = true;
        simplificar(pontos, toleranciaKm, 0, pontos.size() - 1, manter);

        List<NoRota> resultado = new ArrayList<>();
        for (int i = 0; i < pontos.size(); i++) {
            if (manter[i]) {
                resultado.add(pontos.get(i));
            }
        }
        return resultado;
    }

    private static void simplificar(List<NoRota> pontos, double toleranciaKm,
                                    int inicio, int fim, boolean[] manter) {
        if (fim <= inicio + 1) {
            return;
        }
        double maior = 0.0;
        int indice = -1;
        NoRota a = pontos.get(inicio);
        NoRota b = pontos.get(fim);
        for (int i = inicio + 1; i < fim; i++) {
            double d = distanciaPerpendicularKm(pontos.get(i), a, b);
            if (d > maior) {
                maior = d;
                indice = i;
            }
        }
        if (indice != -1 && maior > toleranciaKm) {
            manter[indice] = true;
            simplificar(pontos, toleranciaKm, inicio, indice, manter);
            simplificar(pontos, toleranciaKm, indice, fim, manter);
        }
    }

    /**
     * Distância perpendicular (em km) do ponto {@code p} ao segmento {@code a}-{@code b},
     * usando projeção equiretangular local — suficiente para simplificação.
     */
    private static double distanciaPerpendicularKm(NoRota p, NoRota a, NoRota b) {
        double latMedia = Math.toRadians((a.latitude() + b.latitude()) / 2.0);
        double kx = KM_POR_GRAU_LON * Math.cos(latMedia);
        double ky = KM_POR_GRAU_LAT;

        double ax = a.longitude() * kx;
        double ay = a.latitude() * ky;
        double bx = b.longitude() * kx;
        double by = b.latitude() * ky;
        double px = p.longitude() * kx;
        double py = p.latitude() * ky;

        double dx = bx - ax;
        double dy = by - ay;
        double len2 = dx * dx + dy * dy;
        if (len2 == 0.0) {
            double ex = px - ax;
            double ey = py - ay;
            return Math.sqrt(ex * ex + ey * ey);
        }
        double t = ((px - ax) * dx + (py - ay) * dy) / len2;
        t = Math.max(0.0, Math.min(1.0, t));
        double cx = ax + t * dx;
        double cy = ay + t * dy;
        double ox = px - cx;
        double oy = py - cy;
        return Math.sqrt(ox * ox + oy * oy);
    }
}
