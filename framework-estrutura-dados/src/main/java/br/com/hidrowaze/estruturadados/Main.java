package br.com.hidrowaze.estruturadados;

import br.com.hidrowaze.estruturadados.conjunto.Conjunto;
import br.com.hidrowaze.estruturadados.fila.Fila;
import br.com.hidrowaze.estruturadados.lista.ListaDuplamenteLigada;
import br.com.hidrowaze.estruturadados.lista.ListaLigada;
import br.com.hidrowaze.estruturadados.modelo.Pessoa;
import br.com.hidrowaze.estruturadados.pilha.Pilha;
import br.com.hidrowaze.estruturadados.vetor.Vetor;

/**
 * Demonstracao executavel das estruturas de dados do framework.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Vetor ===");
        demonstrarVetor();
        System.out.println();
        System.out.println("=== Lista Ligada ===");
        demonstrarListaLigada();
        System.out.println();
        System.out.println("=== Lista Duplamente Ligada ===");
        demonstrarListaDuplamenteLigada();
        System.out.println();
        System.out.println("=== Pilha ===");
        demonstrarPilha();
        System.out.println();
        System.out.println("=== Fila ===");
        demonstrarFila();
        System.out.println();
        System.out.println("=== Conjunto ===");
        demonstrarConjunto();
    }

    private static void demonstrarVetor() {
        Vetor<Pessoa> vetor = new Vetor<>();
        vetor.inserir(new Pessoa(1, "Ana"));
        vetor.inserir(new Pessoa(2, "Bruno"));
        vetor.inserir(new Pessoa(3, "Carla"));
        vetor.inserirEm(1, new Pessoa(4, "Daniel"));
        System.out.println(vetor);
        System.out.println("tamanho=" + vetor.tamanho() + " | contem Bruno? " + vetor.contem(new Pessoa(2, "Bruno")));
        vetor.remover(1);
        System.out.println("apos remover indice 1 -> " + vetor);
    }

    private static void demonstrarListaLigada() {
        ListaLigada<Pessoa> lista = new ListaLigada<>();
        lista.inserir(new Pessoa(1, "Ana"));
        lista.inserir(new Pessoa(2, "Bruno"));
        lista.inserir(new Pessoa(3, "Carla"));
        lista.inserirPrimeiro(new Pessoa(4, "Zero"));
        lista.inserirEm(2, new Pessoa(5, "Meio"));
        System.out.println(lista);
        System.out.println("indice de Carla=" + lista.indice(new Pessoa(3, "Carla")));
        lista.remover(0);
        System.out.println("apos remover primeiro -> " + lista);
    }

    private static void demonstrarListaDuplamenteLigada() {
        ListaDuplamenteLigada<Pessoa> lista = new ListaDuplamenteLigada<>();
        lista.inserir(new Pessoa(1, "Ana"));
        lista.inserir(new Pessoa(2, "Bruno"));
        lista.inserir(new Pessoa(3, "Carla"));
        lista.inserirEm(1, new Pessoa(4, "Meio"));
        System.out.println(lista);
        System.out.println("ultimo removido: " + lista.removerUltimo());
        System.out.println(lista);
    }

    private static void demonstrarPilha() {
        Pilha<Pessoa> pilha = new Pilha<>();
        pilha.empilhar(new Pessoa(1, "A"));
        pilha.empilhar(new Pessoa(2, "B"));
        pilha.empilhar(new Pessoa(3, "C"));
        System.out.println("topo=" + pilha.topo());
        System.out.println("desempilhado=" + pilha.desempilhar());
        System.out.println("desempilhado=" + pilha.desempilhar());
        System.out.println("restante: " + pilha);
    }

    private static void demonstrarFila() {
        Fila<Pessoa> fila = new Fila<>();
        fila.enfileirar(new Pessoa(1, "A"));
        fila.enfileirar(new Pessoa(2, "B"));
        fila.enfileirar(new Pessoa(3, "C"));
        System.out.println("primeiro=" + fila.primeiro());
        System.out.println("desenfileirado=" + fila.desenfileirar());
        System.out.println("restante: " + fila);
    }

    private static void demonstrarConjunto() {
        Conjunto<Pessoa> conjunto = new Conjunto<>();
        System.out.println("inserir Pessoa(1, Ana) -> " + conjunto.inserir(new Pessoa(1, "Ana")));
        System.out.println("inserir Pessoa(1, Ana) de novo -> " + conjunto.inserir(new Pessoa(1, "Ana")));
        System.out.println("inserir Pessoa(2, Bruno) -> " + conjunto.inserir(new Pessoa(2, "Bruno")));
        System.out.println(conjunto);
    }
}
