package br.com.hidrowaze.estruturadados.vetor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Vetor dinamico (array redimensionavel) generico.
 *
 * <p>Implementa as operacoes basicas de uma lista baseada em array:
 * insercao no fim, insercao em posicao, recuperacao, remocao e busca.
 * Quando a capacidade e atingida, o array interno cresce automaticamente.</p>
 *
 * @param <T> tipo dos elementos armazenados
 */
public class Vetor<T> {

    private static final int CAPACIDADE_INICIAL = 3;

    private Object[] elementos;
    private int tamanho;

    public Vetor() {
        this.elementos = new Object[CAPACIDADE_INICIAL];
        this.tamanho = 0;
    }

    public Vetor(int capacidade) {
        if (capacidade < 0) {
            throw new IllegalArgumentException("Capacidade nao pode ser negativa: " + capacidade);
        }
        this.elementos = new Object[capacidade];
        this.tamanho = 0;
    }

    public void inserir(T elemento) {
        garantirCapacidade();
        this.elementos[this.tamanho] = elemento;
        this.tamanho++;
    }

    public void inserirEm(int posicao, T elemento) {
        validarPosicaoInsercao(posicao);
        garantirCapacidade();
        for (int i = this.tamanho; i > posicao; i--) {
            this.elementos[i] = this.elementos[i - 1];
        }
        this.elementos[posicao] = elemento;
        this.tamanho++;
    }

    @SuppressWarnings("unchecked")
    public T recuperar(int posicao) {
        validarPosicao(posicao);
        return (T) this.elementos[posicao];
    }

    public int tamanho() {
        return this.tamanho;
    }

    public boolean estaVazio() {
        return this.tamanho == 0;
    }

    public boolean contem(T elemento) {
        return indice(elemento) != -1;
    }

    public int indice(T elemento) {
        for (int i = 0; i < this.tamanho; i++) {
            T atual = recuperar(i);
            if (atual != null && atual.equals(elemento)) {
                return i;
            }
        }
        return -1;
    }

    public void remover(int posicao) {
        validarPosicao(posicao);
        for (int i = posicao; i < this.tamanho - 1; i++) {
            this.elementos[i] = this.elementos[i + 1];
        }
        this.elementos[this.tamanho - 1] = null;
        this.tamanho--;
    }

    public void remover(T elemento) {
        int posicao = indice(elemento);
        if (posicao == -1) {
            throw new IllegalArgumentException("Elemento inexistente: " + elemento);
        }
        remover(posicao);
    }

    /**
     * Troca os elementos das posições {@code i} e {@code j}.
     */
    public void trocar(int i, int j) {
        validarPosicao(i);
        validarPosicao(j);
        T temporario = recuperar(i);
        this.elementos[i] = this.elementos[j];
        this.elementos[j] = temporario;
    }

    /**
     * Retorna uma cópia dos elementos válidos (tamanho lógico) em ordem.
     */
    public List<T> paraLista() {
        List<T> lista = new ArrayList<>(this.tamanho);
        for (int i = 0; i < this.tamanho; i++) {
            lista.add(recuperar(i));
        }
        return lista;
    }

    private void garantirCapacidade() {
        if (this.tamanho >= this.elementos.length) {
            int novaCapacidade = Math.max(this.elementos.length * 2, CAPACIDADE_INICIAL);
            this.elementos = Arrays.copyOf(this.elementos, novaCapacidade);
        }
    }

    private void validarPosicao(int posicao) {
        if (posicao < 0 || posicao >= this.tamanho) {
            throw new IllegalArgumentException("Posicao invalida: " + posicao);
        }
    }

    private void validarPosicaoInsercao(int posicao) {
        if (posicao < 0 || posicao > this.tamanho) {
            throw new IllegalArgumentException("Posicao de insercao invalida: " + posicao);
        }
    }

    @Override
    public String toString() {
        Object[] exibicao = Arrays.copyOf(this.elementos, this.tamanho);
        return "Vetor " + Arrays.toString(exibicao);
    }
}
