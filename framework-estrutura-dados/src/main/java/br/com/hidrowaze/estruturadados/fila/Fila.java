package br.com.hidrowaze.estruturadados.fila;

import br.com.hidrowaze.estruturadados.lista.ListaLigada;

/**
 * Fila (FIFO) construida sobre uma lista simplesmente ligada.
 *
 * @param <T> tipo dos elementos armazenados
 */
public class Fila<T> {

    private final ListaLigada<T> elementos;

    public Fila() {
        this.elementos = new ListaLigada<>();
    }

    public void enfileirar(T elemento) {
        this.elementos.inserir(elemento);
    }

    public T desenfileirar() {
        if (estaVazia()) {
            return null;
        }
        T resultado = this.elementos.recuperar(0);
        this.elementos.remover(0);
        return resultado;
    }

    public T primeiro() {
        if (estaVazia()) {
            return null;
        }
        return this.elementos.recuperar(0);
    }

    public boolean estaVazia() {
        return this.elementos.estaVazia();
    }

    public int tamanho() {
        return this.elementos.tamanho();
    }

    @Override
    public String toString() {
        return "Fila " + this.elementos;
    }
}
