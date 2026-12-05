package br.com.hidrowaze.estruturadados.lista;

/**
 * Lista duplamente ligada generica.
 *
 * @param <T> tipo dos elementos armazenados
 */
public class ListaDuplamenteLigada<T> {

    private NoDuplo<T> primeiroNo;
    private NoDuplo<T> ultimoNo;
    private int tamanho;

    public ListaDuplamenteLigada() {
        this.primeiroNo = null;
        this.ultimoNo = null;
        this.tamanho = 0;
    }

    public void inserir(T elemento) {
        inserirNoFim(elemento);
    }

    public void inserirNoFim(T elemento) {
        NoDuplo<T> novoNo = new NoDuplo<>(elemento);
        if (estaVazia()) {
            this.primeiroNo = novoNo;
            this.ultimoNo = novoNo;
        } else {
            novoNo.setAnterior(this.ultimoNo);
            this.ultimoNo.setProximo(novoNo);
            this.ultimoNo = novoNo;
        }
        this.tamanho++;
    }

    public void inserirNoInicio(T elemento) {
        NoDuplo<T> novoNo = new NoDuplo<>(elemento);
        if (estaVazia()) {
            this.primeiroNo = novoNo;
            this.ultimoNo = novoNo;
        } else {
            novoNo.setProximo(this.primeiroNo);
            this.primeiroNo.setAnterior(novoNo);
            this.primeiroNo = novoNo;
        }
        this.tamanho++;
    }

    public void inserirEm(int posicao, T elemento) {
        if (posicao < 0 || posicao > this.tamanho) {
            throw new IllegalArgumentException("Posicao de insercao invalida: " + posicao);
        }
        if (posicao == 0) {
            inserirNoInicio(elemento);
            return;
        }
        if (posicao == this.tamanho) {
            inserirNoFim(elemento);
            return;
        }
        NoDuplo<T> noAtual = recuperarNo(posicao);
        NoDuplo<T> novoNo = new NoDuplo<>(elemento);
        NoDuplo<T> noAnterior = noAtual.getAnterior();
        novoNo.setAnterior(noAnterior);
        novoNo.setProximo(noAtual);
        noAnterior.setProximo(novoNo);
        noAtual.setAnterior(novoNo);
        this.tamanho++;
    }

    public T recuperar(int posicao) {
        return recuperarNo(posicao).getElemento();
    }

    public T removerUltimo() {
        if (estaVazia()) {
            return null;
        }
        T elemento = this.ultimoNo.getElemento();
        if (this.tamanho == 1) {
            this.primeiroNo = null;
            this.ultimoNo = null;
        } else {
            NoDuplo<T> penultimo = this.ultimoNo.getAnterior();
            penultimo.setProximo(null);
            this.ultimoNo = penultimo;
        }
        this.tamanho--;
        return elemento;
    }

    public void remover(int posicao) {
        if (posicao < 0 || posicao >= this.tamanho) {
            throw new IllegalArgumentException("Posicao invalida: " + posicao);
        }
        if (posicao == 0) {
            this.primeiroNo = this.primeiroNo.getProximo();
            if (this.primeiroNo != null) {
                this.primeiroNo.setAnterior(null);
            } else {
                this.ultimoNo = null;
            }
        } else if (posicao == this.tamanho - 1) {
            removerUltimo();
            return;
        } else {
            NoDuplo<T> noRemovido = recuperarNo(posicao);
            NoDuplo<T> noAnterior = noRemovido.getAnterior();
            NoDuplo<T> noProximo = noRemovido.getProximo();
            noAnterior.setProximo(noProximo);
            noProximo.setAnterior(noAnterior);
        }
        this.tamanho--;
    }

    public void remover(T elemento) {
        int posicao = indice(elemento);
        if (posicao == -1) {
            throw new IllegalArgumentException("Elemento inexistente: " + elemento);
        }
        remover(posicao);
    }

    public boolean contem(T elemento) {
        return indice(elemento) != -1;
    }

    public int indice(T elemento) {
        NoDuplo<T> noAtual = this.primeiroNo;
        int i = 0;
        while (noAtual != null) {
            if (noAtual.getElemento() != null && noAtual.getElemento().equals(elemento)) {
                return i;
            }
            noAtual = noAtual.getProximo();
            i++;
        }
        return -1;
    }

    public int tamanho() {
        return this.tamanho;
    }

    public boolean estaVazia() {
        return this.tamanho == 0;
    }

    private NoDuplo<T> recuperarNo(int posicao) {
        if (posicao < 0 || posicao >= this.tamanho) {
            throw new IllegalArgumentException("Posicao invalida: " + posicao);
        }
        NoDuplo<T> noAtual;
        if (posicao <= this.tamanho / 2) {
            noAtual = this.primeiroNo;
            for (int i = 0; i < posicao; i++) {
                noAtual = noAtual.getProximo();
            }
        } else {
            noAtual = this.ultimoNo;
            for (int i = this.tamanho - 1; i > posicao; i--) {
                noAtual = noAtual.getAnterior();
            }
        }
        return noAtual;
    }

    @Override
    public String toString() {
        if (estaVazia()) {
            return "ListaDuplamenteLigada []";
        }
        StringBuilder sb = new StringBuilder("ListaDuplamenteLigada [");
        NoDuplo<T> noAtual = this.primeiroNo;
        while (noAtual != null) {
            sb.append(noAtual.getElemento() != null ? noAtual.getElemento().toString() : "<NULO>");
            noAtual = noAtual.getProximo();
            if (noAtual != null) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
