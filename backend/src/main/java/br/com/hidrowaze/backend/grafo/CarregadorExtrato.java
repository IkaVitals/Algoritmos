package br.com.hidrowaze.backend.grafo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Carrega o grafo a partir do extrato compacto (nos.csv e arestas.csv).
 *
 * <p>Formato esperado:</p>
 * <ul>
 *   <li>nos.csv: {@code node_id,lon,lat}</li>
 *   <li>arestas.csv: {@code fid,origem,destino,comprimento_km}</li>
 * </ul>
 */
public final class CarregadorExtrato {

    private CarregadorExtrato() {
    }

    public static Grafo carregar(Path diretorio) {
        Path arquivoNos = diretorio.resolve("nos.csv");
        Path arquivoArestas = diretorio.resolve("arestas.csv");

        if (!Files.isRegularFile(arquivoNos) || !Files.isRegularFile(arquivoArestas)) {
            throw new IllegalArgumentException(
                    "Extrato não encontrado em " + diretorio.toAbsolutePath()
                            + ". Execute data/gerar_extrato.py primeiro.");
        }

        Grafo grafo = new Grafo();
        carregarNos(arquivoNos, grafo);
        carregarArestas(arquivoArestas, grafo);
        return grafo;
    }

    private static void carregarNos(Path arquivo, Grafo grafo) {
        try (BufferedReader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine(); // cabeçalho
            while ((linha = reader.readLine()) != null) {
                String[] campos = linha.split(",");
                if (campos.length < 3) {
                    continue;
                }
                String id = campos[0].trim();
                double lon = Double.parseDouble(campos[1].trim());
                double lat = Double.parseDouble(campos[2].trim());
                grafo.adicionarNo(new No(id, lon, lat));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler " + arquivo, e);
        }
    }

    private static void carregarArestas(Path arquivo, Grafo grafo) {
        try (BufferedReader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine(); // cabeçalho
            while ((linha = reader.readLine()) != null) {
                String[] campos = linha.split(",");
                if (campos.length < 4) {
                    continue;
                }
                long fid = Long.parseLong(campos[0].trim());
                String origem = campos[1].trim();
                String destino = campos[2].trim();
                double km = Double.parseDouble(campos[3].trim());
                grafo.adicionarAresta(origem, destino, km, fid);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler " + arquivo, e);
        }
    }
}
