package br.com.hidrowaze.backend.geo;

/**
 * Cálculo de distâncias geodésicas usando a fórmula de Haversine.
 *
 * <p>O raio da Terra utilizado (6371.0088 km) é o mesmo do TCC-HidroWaze,
 * mantendo a consistência dos pesos e da heurística do A*.</p>
 */
public final class Haversine {

    public static final double RAIO_TERRA_KM = 6371.0088;

    private Haversine() {
    }

    /**
     * Distância geodésica aproximada entre dois pontos, em quilômetros.
     *
     * @param lon1 longitude do primeiro ponto
     * @param lat1 latitude do primeiro ponto
     * @param lon2 longitude do segundo ponto
     * @param lat2 latitude do segundo ponto
     * @return distância em km
     */
    public static double distanciaKm(double lon1, double lat1, double lon2, double lat2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        return RAIO_TERRA_KM * c;
    }
}
