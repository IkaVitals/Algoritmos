package br.com.hidrowaze.estruturadados.lista;

/**
 * Lista simplesmente ligada generica.
 *
 * @param <T> tipo dos elementos armazenados
 */
public class ListaLigada<T> {

    private No<T> primeiroNo;
    private No<T> ultimoNo;
    private int tamanho;

    public ListaLigada() {
        this.primeiroNo = null;
        this.ultimoNo = null;
        this.tamanho = 0;
    }

    public void inserir(T elemento) {
        No<T> novoNo = new No<>(elemento);
        if (estaVazia()) {
            this.primeiroNo = novoNo;
        } else {
            this.ultimoNo.setProximo(novoNo);
        }
        this.ultimoNo = novoNo;
        this.tamanho++;
    }

    public void inserirPrimeiro(T elemento) {
        inserirEm(0, elemento);
    }

    public void inserirEm(int posicao, T elemento) {
        if (posicao < 0 || posicao > this.tamanho) {
            throw new IllegalArgumentException("Posicao de insercao invalida: " + posicao);
        }
        if (posicao == 0) {
            No<T> novoNo = new No<>(elemento, this.primeiroNo);
            this.primeiroNo = novoNo;
            if (this.ultimoNo == null) {
                this.ultimoNo = novoNo;
            }
        } else if (posicao == this.tamanho) {
            inserir(elemento);
            return;
        } else {
            No<T> noAnterior = recuperarNo(posicao - 1);
            No<T> novoNo = new No<>(elemento, noAnterior.getProximo());
            noAnterior.setProximo(novoNo);
        }
        this.tamanho++;
    }

    public T recuperar(int posicao) {
        return recuperarNo(posicao).getElemento();
    }

    public boolean contem(T elemento) {
        return indice(elemento) != -1;
    }

    public int indice(T elemento) {
        No<T> noAtual = this.primeiroNo;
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

    public void remover(int posicao) {
        if (posicao < 0 || posicao >= this.tamanho) {
            throw new IllegalArgumentException("Posicao invalida: " + posicao);
        }
        if (posicao == 0) {
            this.primeiroNo = this.primeiroNo.getProximo();
            if (this.tamanho == 1) {
                this.ultimoNo = null;
            }
        } else {
            No<T> noAnterior = recuperarNo(posicao - 1);
            No<T> noRemovido = noAnterior.getProximo();
            noAnterior.setProximo(noRemovido.getProximo());
            if (posicao == this.tamanho - 1) {
                this.ultimoNo = noAnterior;
            }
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

    public int tamanho() {
        return this.tamanho;
    }

    public boolean estaVazia() {
        return this.tamanho == 0;
    }

    private No<T> recuperarNo(int posicao) {
        if (posicao < 0 || posicao >= this.tamanho) {
            throw new IllegalArgumentException("Posicao invalida: " + posicao);
        }
        No<T> noAtual = this.primeiroNo;
        for (int i = 0; i < posicao; i++) {
            noAtual = noAtual.getProximo();
        }
        return noAtual;
    }

    @Override
    public String toString() {
        if (estaVazia()) {
            return "ListaLigada []";
        }
        StringBuilder sb = new StringBuilder("ListaLigada [");
        No<T> noAtual = this.primeiroNo;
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
