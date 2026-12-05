package br.com.hidrowaze.backend.servico;

import br.com.hidrowaze.estruturadados.ordenacao.Ordenacao;
import br.com.hidrowaze.estruturadados.ordenacao.ResultadoOrdenacao;
import br.com.hidrowaze.estruturadados.vetor.Vetor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Executa algoritmos de ordenação sobre o framework de estruturas de dados.
 */
@Service
public class OrdenacaoService {

    public ResultadoOrdenacao executar(String algoritmo, List<Integer> elementos) {
        Vetor<Integer> vetor = new Vetor<>();
        for (Integer elemento : elementos) {
            vetor.inserir(elemento);
        }

        return switch (algoritmo.toLowerCase(Locale.ROOT)) {
            case "bubble" -> Ordenacao.bubbleSort(vetor);
            case "selection" -> Ordenacao.selectionSort(vetor);
            case "insertion" -> Ordenacao.insertionSort(vetor);
            default -> throw new IllegalArgumentException("Algoritmo desconhecido: " + algoritmo);
        };
    }
}
