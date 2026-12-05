package br.com.hidrowaze.estruturadados.conjunto;

import br.com.hidrowaze.estruturadados.lista.ListaLigada;

/**
 * Conjunto (colecao sem elementos duplicados) construido sobre uma lista ligada.
 *
 * @param <T> tipo dos elementos armazenados
 */
public class Conjunto<T> {

    private final ListaLigada<T> elementos;

    public Conjunto() {
        this.elementos = new ListaLigada<>();
    }

    public boolean inserir(T elemento) {
        if (elemento != null && !contem(elemento)) {
            this.elementos.inserir(elemento);
            return true;
        }
        return false;
    }

    public boolean contem(T elemento) {
        return this.elementos.contem(elemento);
    }

    public void remover(T elemento) {
        this.elementos.remover(elemento);
    }

    public T recuperar(int posicao) {
        return this.elementos.recuperar(posicao);
    }

    public int tamanho() {
        return this.elementos.tamanho();
    }

    public boolean estaVazio() {
        return this.elementos.estaVazia();
    }

    @Override
    public String toString() {
        return "Conjunto " + this.elementos;
    }
}
