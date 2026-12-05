package br.com.hidrowaze.backend.servico;

import br.com.hidrowaze.backend.rota.NoRota;
import br.com.hidrowaze.backend.rota.ResultadoRota;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Persistência das rotas calculadas (tabelas {@code rotas} e {@code rota_arestas}).
 */
@Repository
public class RotaRepository {

    private final JdbcTemplate jdbc;

    public RotaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public UUID salvar(ResultadoRota rota, double toleranciaKm) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                        INSERT INTO rotas (id, algoritmo, origem, destino, distancia_km,
                                           nos_expandidos, tempo_ms, tolerancia_km, criada_em)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                id, rota.algoritmo(), rota.origem(), rota.destino(),
                rota.distanciaKm(), rota.nosExpandidos(), rota.tempoMs(),
                toleranciaKm, Timestamp.from(Instant.now()));

        List<NoRota> pontos = rota.caminhoSimplificado();
        List<Object[]> batch = new ArrayList<>(pontos.size());
        for (int i = 0; i < pontos.size(); i++) {
            NoRota no = pontos.get(i);
            batch.add(new Object[]{id, i, no.id(), no.longitude(), no.latitude()});
        }
        jdbc.batchUpdate("""
                        INSERT INTO rota_arestas (rota_id, sequencia, node_id, longitude, latitude)
                        VALUES (?, ?, ?, ?, ?)
                        """,
                batch);
        return id;
    }

    public List<Map<String, Object>> listar() {
        return jdbc.queryForList("""
                        SELECT id, algoritmo, origem, destino, distancia_km,
                               nos_expandidos, tempo_ms, tolerancia_km, criada_em
                        FROM rotas
                        ORDER BY criada_em DESC
                        LIMIT 50
                        """);
    }

    /**
     * Busca a geometria (LINESTRING simplificada) dos trechos informados.
     *
     * @param fids identificadores dos trechos
     * @return mapa fid -> lista de pontos (longitude/latitude) da geometria
     */
    public Map<Long, List<NoRota>> buscarGeometria(List<Long> fids) {
        if (fids.isEmpty()) {
            return Map.of();
        }
        String in = fids.stream().distinct().map(String::valueOf).collect(Collectors.joining(","));
        String sql = "SELECT fid, ST_AsText(geom) AS wkt FROM arestas_geometria WHERE fid IN (" + in + ")";
        Map<Long, List<NoRota>> resultado = new HashMap<>();
        for (Map<String, Object> linha : jdbc.queryForList(sql)) {
            long fid = ((Number) linha.get("fid")).longValue();
            String wkt = (String) linha.get("wkt");
            resultado.put(fid, parseWkt(wkt));
        }
        return resultado;
    }

    private static List<NoRota> parseWkt(String wkt) {
        int inicio = wkt.indexOf('(');
        int fim = wkt.lastIndexOf(')');
        if (inicio < 0 || fim <= inicio) {
            return List.of();
        }
        String corpo = wkt.substring(inicio + 1, fim);
        List<NoRota> pontos = new ArrayList<>();
        for (String par : corpo.split(",")) {
            String[] c = par.trim().split("\\s+");
            if (c.length >= 2) {
                pontos.add(new NoRota("", Double.parseDouble(c[0]), Double.parseDouble(c[1])));
            }
        }
        return pontos;
    }

    public Optional<Map<String, Object>> buscar(UUID id) {
        List<Map<String, Object>> rotas = jdbc.queryForList("""
                        SELECT id, algoritmo, origem, destino, distancia_km,
                               nos_expandidos, tempo_ms, tolerancia_km, criada_em
                        FROM rotas
                        WHERE id = ?
                        """, id);
        if (rotas.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> rota = rotas.get(0);
        List<Map<String, Object>> caminho = jdbc.queryForList("""
                        SELECT node_id, longitude, latitude
                        FROM rota_arestas
                        WHERE rota_id = ?
                        ORDER BY sequencia
                        """, id);
        rota.put("caminho", caminho);
        return Optional.of(rota);
    }
}
