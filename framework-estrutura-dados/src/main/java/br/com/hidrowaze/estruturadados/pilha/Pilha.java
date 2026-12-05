package br.com.hidrowaze.estruturadados.pilha;

import br.com.hidrowaze.estruturadados.lista.ListaDuplamenteLigada;

/**
 * Pilha (LIFO) construida sobre uma lista duplamente ligada.
 *
 * @param <T> tipo dos elementos armazenados
 */
public class Pilha<T> {

    private final ListaDuplamenteLigada<T> elementos;

    public Pilha() {
        this.elementos = new ListaDuplamenteLigada<>();
    }

    public void empilhar(T elemento) {
        this.elementos.inserirNoFim(elemento);
    }

    public T desempilhar() {
        if (estaVazia()) {
            return null;
        }
        return this.elementos.removerUltimo();
    }

    public T topo() {
        if (estaVazia()) {
            return null;
        }
        return this.elementos.recuperar(this.elementos.tamanho() - 1);
    }

    public boolean estaVazia() {
        return this.elementos.estaVazia();
    }

    public int tamanho() {
        return this.elementos.tamanho();
    }

    @Override
    public String toString() {
        return "Pilha " + this.elementos;
    }
}
