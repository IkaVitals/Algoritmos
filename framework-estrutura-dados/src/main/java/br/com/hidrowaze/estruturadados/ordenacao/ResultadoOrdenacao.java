package br.com.hidrowaze.estruturadados.ordenacao;

import java.util.List;

/**
 * Resultado completo de uma ordenação executada sobre o framework.
 */
public class ResultadoOrdenacao {

    private final String algoritmo;
    private final String estrutura;
    private final List<PassoOrdenacao> passos;
    private final List<Integer> estadoFinal;
    private final long comparacoes;
    private final long trocas;

    public ResultadoOrdenacao(String algoritmo, String estrutura, List<PassoOrdenacao> passos,
                              List<Integer> estadoFinal, long comparacoes, long trocas) {
        this.algoritmo = algoritmo;
        this.estrutura = estrutura;
        this.passos = passos;
        this.estadoFinal = estadoFinal;
        this.comparacoes = comparacoes;
        this.trocas = trocas;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public String getEstrutura() {
        return estrutura;
    }

    public List<PassoOrdenacao> getPassos() {
        return passos;
    }

    public List<Integer> getEstadoFinal() {
        return estadoFinal;
    }

    public long getComparacoes() {
        return comparacoes;
    }

    public long getTrocas() {
        return trocas;
    }
}
