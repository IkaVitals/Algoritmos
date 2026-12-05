package br.com.hidrowaze.estruturadados;

import br.com.hidrowaze.estruturadados.ordenacao.Ordenacao;
import br.com.hidrowaze.estruturadados.ordenacao.ResultadoOrdenacao;
import br.com.hidrowaze.estruturadados.vetor.Vetor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrdenacaoTest {

    private Vetor<Integer> vetorDe(int... valores) {
        Vetor<Integer> vetor = new Vetor<>();
        for (int v : valores) {
            vetor.inserir(v);
        }
        return vetor;
    }

    private void validar(ResultadoOrdenacao resultado) {
        List<Integer> finalState = resultado.getEstadoFinal();
        assertEquals(6, finalState.size());
        for (int i = 1; i < finalState.size(); i++) {
            assertTrue(finalState.get(i - 1) <= finalState.get(i), "fora de ordem em " + i);
        }
        assertFalse(resultado.getPassos().isEmpty(), "deve registrar passos");
    }

    @Test
    void bubbleSortOrdena() {
        validar(Ordenacao.bubbleSort(vetorDe(5, 3, 8, 1, 9, 2)));
    }

    @Test
    void selectionSortOrdena() {
        validar(Ordenacao.selectionSort(vetorDe(9, 1, 7, 4, 6, 3)));
    }

    @Test
    void insertionSortOrdena() {
        validar(Ordenacao.insertionSort(vetorDe(4, 2, 6, 8, 1, 3)));
    }

    @Test
    void vetorTrocarTrocaElementos() {
        Vetor<Integer> vetor = vetorDe(1, 2, 3);
        vetor.trocar(0, 2);
        assertEquals(List.of(3, 2, 1), vetor.paraLista());
    }
}
