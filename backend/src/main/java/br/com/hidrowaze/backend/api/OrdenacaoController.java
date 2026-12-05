package br.com.hidrowaze.backend.api;

import br.com.hidrowaze.backend.servico.OrdenacaoService;
import br.com.hidrowaze.estruturadados.ordenacao.ResultadoOrdenacao;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API de demonstração dos algoritmos de ordenação executados pelo framework.
 */
@RestController
@RequestMapping("/api/ordenacao")
public class OrdenacaoController {

    private final OrdenacaoService service;

    public OrdenacaoController(OrdenacaoService service) {
        this.service = service;
    }

    @PostMapping("/executar")
    public ResultadoOrdenacao executar(@RequestBody RequisicaoOrdenacao requisicao) {
        return service.executar(requisicao.algoritmo(), requisicao.elementos());
    }

    /**
     * Corpo da requisição de ordenação.
     */
    public record RequisicaoOrdenacao(String algoritmo, List<Integer> elementos) {
    }
}
