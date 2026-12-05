package br.com.hidrowaze.backend.api;

import br.com.hidrowaze.backend.rota.ResultadoRota;
import br.com.hidrowaze.backend.servico.Cidade;
import br.com.hidrowaze.backend.servico.RoteamentoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * API REST de roteamento fluvial.
 */
@RestController
@RequestMapping("/api")
public class RotaController {

    private final RoteamentoService service;

    public RotaController(RoteamentoService service) {
        this.service = service;
    }

    @GetMapping("/cidades")
    public List<Cidade> cidades() {
        return service.cidades();
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "nos", service.quantidadeNos(),
                "arestas", service.quantidadeArestas()
        );
    }

    @GetMapping("/rotas")
    public List<Map<String, Object>> rotas() {
        return service.rotasSalvas();
    }

    @GetMapping("/rotas/{id}")
    public Map<String, Object> rotaPorId(@PathVariable UUID id) {
        return service.rotaSalva(id);
    }

    @GetMapping("/rota")
    public ResultadoRota rota(@RequestParam String origem,
                              @RequestParam String destino,
                              @RequestParam(defaultValue = "astar") String algoritmo,
                              @RequestParam(defaultValue = "0.1") double tolerancia) {
        return service.rotaPorCidade(origem, destino, algoritmo, tolerancia);
    }

    @GetMapping("/rota/coordenadas")
    public ResultadoRota rotaPorCoordenadas(@RequestParam double lon1,
                                            @RequestParam double lat1,
                                            @RequestParam double lon2,
                                            @RequestParam double lat2,
                                            @RequestParam(defaultValue = "astar") String algoritmo,
                                            @RequestParam(defaultValue = "0.1") double tolerancia) {
        return service.rotaPorCoordenadas(lon1, lat1, lon2, lat2, algoritmo, tolerancia);
    }
}
