package br.com.hidrowaze.estruturadados.ordenacao;

import java.util.List;

/**
 * Um passo da execução de um algoritmo de ordenação.
 *
 * <p>Representa uma comparação ou troca realizada pelo algoritmo, junto com
 * o estado do {@link br.com.hidrowaze.estruturadados.vetor.Vetor} naquele momento.</p>
 */
public class PassoOrdenacao {

    private final int[] indices;
    private final String operacao;
    private final List<Integer> estado;

    public PassoOrdenacao(int[] indices, String operacao, List<Integer> estado) {
        this.indices = indices;
        this.operacao = operacao;
        this.estado = estado;
    }

    public int[] getIndices() {
        return indices;
    }

    public String getOperacao() {
        return operacao;
    }

    public List<Integer> getEstado() {
        return estado;
    }
}
