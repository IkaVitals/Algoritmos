package br.com.hidrowaze.backend.servico;

import br.com.hidrowaze.backend.grafo.CarregadorExtrato;
import br.com.hidrowaze.backend.grafo.Grafo;
import br.com.hidrowaze.backend.rota.AEstrela;
import br.com.hidrowaze.backend.rota.DouglasPeucker;
import br.com.hidrowaze.backend.rota.NoRota;
import br.com.hidrowaze.backend.rota.ResultadoRota;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Serviço de roteamento: mantém o grafo carregado e calcula rotas A* e Dijkstra.
 */
@Service
public class RoteamentoService {

    private final Grafo grafo;
    private final HidroWazeProperties properties;

    public RoteamentoService(HidroWazeProperties properties) {
        this.properties = properties;
        Path diretorio = resolverDiretorio(properties.diretorioDados());
        this.grafo = CarregadorExtrato.carregar(diretorio);
    }

    public List<Cidade> cidades() {
        return properties.cidades();
    }

    public int quantidadeNos() {
        return grafo.quantidadeNos();
    }

    public int quantidadeArestas() {
        return grafo.quantidadeArestas();
    }

    public ResultadoRota rotaPorCidade(String origemNome, String destinoNome, String algoritmo, double toleranciaKm) {
        Cidade origem = encontrarCidade(origemNome);
        Cidade destino = encontrarCidade(destinoNome);
        return rotaPorCoordenadas(
                origem.longitude(), origem.latitude(),
                destino.longitude(), destino.latitude(),
                algoritmo, toleranciaKm);
    }

    public ResultadoRota rotaPorCoordenadas(double lon1, double lat1, double lon2, double lat2,
                                            String algoritmo, double toleranciaKm) {
        String origem = grafo.noMaisProximo(lon1, lat1);
        String destino = grafo.noMaisProximo(lon2, lat2);
        ResultadoRota resultado = "dijkstra".equalsIgnoreCase(algoritmo)
                ? AEstrela.dijkstra(grafo, origem, destino)
                : AEstrela.astar(grafo, origem, destino);
        List<NoRota> simplificado = DouglasPeucker.simplificar(resultado.caminho(), toleranciaKm);
        return new ResultadoRota(
                resultado.algoritmo(), resultado.origem(), resultado.destino(),
                resultado.distanciaKm(), resultado.nosExpandidos(), resultado.tempoMs(),
                resultado.caminho(), simplificado);
    }

    private Cidade encontrarCidade(String nome) {
        String alvo = normalizar(nome);
        for (Cidade cidade : properties.cidades()) {
            if (normalizar(cidade.nome()).equals(alvo)) {
                return cidade;
            }
        }
        throw new IllegalArgumentException("Cidade desconhecida: " + nome);
    }

    private static String normalizar(String valor) {
        String semAcentos = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT);
    }

    private Path resolverDiretorio(String configurado) {
        String viaPropriedade = System.getProperty("hidrowaze.diretorio-dados");
        String viaAmbiente = System.getenv("HIDROWAZE_DATA_DIR");
        String caminho = viaPropriedade != null ? viaPropriedade
                : (viaAmbiente != null ? viaAmbiente : configurado);
        if (caminho == null || caminho.isBlank()) {
            caminho = "../data";
        }
        Path path = Path.of(caminho);
        if (!path.isAbsolute()) {
            path = Path.of(System.getProperty("user.dir")).resolve(path);
        }
        return path.normalize();
    }
}
