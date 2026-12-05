package br.com.hidrowaze.estruturadados.ordenacao;

import br.com.hidrowaze.estruturadados.vetor.Vetor;

import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmos simples de ordenação executados sobre o {@link Vetor} do framework.
 *
 * <p>Cada algoritmo registra passo a passo as comparações e trocas realizadas,
 * permitindo visualizar como a estrutura de dados é manipulada.</p>
 */
public final class Ordenacao {

    private Ordenacao() {
    }

    public static ResultadoOrdenacao bubbleSort(Vetor<Integer> vetor) {
        List<PassoOrdenacao> passos = new ArrayList<>();
        long comparacoes = 0;
        long trocas = 0;
        int n = vetor.tamanho();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                comparacoes++;
                registrar(passos, vetor, "comparar", j, j + 1);
                if (vetor.recuperar(j) > vetor.recuperar(j + 1)) {
                    vetor.trocar(j, j + 1);
                    trocas++;
                    registrar(passos, vetor, "trocar", j, j + 1);
                }
            }
        }
        return new ResultadoOrdenacao("Bubble Sort", "Vetor", passos, vetor.paraLista(), comparacoes, trocas);
    }

    public static ResultadoOrdenacao selectionSort(Vetor<Integer> vetor) {
        List<PassoOrdenacao> passos = new ArrayList<>();
        long comparacoes = 0;
        long trocas = 0;
        int n = vetor.tamanho();

        for (int i = 0; i < n - 1; i++) {
            int indiceMenor = i;
            for (int j = i + 1; j < n; j++) {
                comparacoes++;
                registrar(passos, vetor, "comparar", indiceMenor, j);
                if (vetor.recuperar(j) < vetor.recuperar(indiceMenor)) {
                    indiceMenor = j;
                }
            }
            if (indiceMenor != i) {
                vetor.trocar(i, indiceMenor);
                trocas++;
                registrar(passos, vetor, "trocar", i, indiceMenor);
            }
        }
        return new ResultadoOrdenacao("Selection Sort", "Vetor", passos, vetor.paraLista(), comparacoes, trocas);
    }

    public static ResultadoOrdenacao insertionSort(Vetor<Integer> vetor) {
        List<PassoOrdenacao> passos = new ArrayList<>();
        long comparacoes = 0;
        long trocas = 0;
        int n = vetor.tamanho();

        for (int i = 1; i < n; i++) {
            int j = i;
            while (j > 0) {
                comparacoes++;
                registrar(passos, vetor, "comparar", j - 1, j);
                if (vetor.recuperar(j - 1) > vetor.recuperar(j)) {
                    vetor.trocar(j - 1, j);
                    trocas++;
                    registrar(passos, vetor, "trocar", j - 1, j);
                    j--;
                } else {
                    break;
                }
            }
        }
        return new ResultadoOrdenacao("Insertion Sort", "Vetor", passos, vetor.paraLista(), comparacoes, trocas);
    }

    private static void registrar(List<PassoOrdenacao> passos, Vetor<Integer> vetor, String operacao, int i, int j) {
        passos.add(new PassoOrdenacao(new int[]{i, j}, operacao, vetor.paraLista()));
    }
}
