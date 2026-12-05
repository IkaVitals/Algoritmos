package br.com.hidrowaze.estruturadados;

import br.com.hidrowaze.estruturadados.conjunto.Conjunto;
import br.com.hidrowaze.estruturadados.fila.Fila;
import br.com.hidrowaze.estruturadados.lista.ListaDuplamenteLigada;
import br.com.hidrowaze.estruturadados.lista.ListaLigada;
import br.com.hidrowaze.estruturadados.pilha.Pilha;
import br.com.hidrowaze.estruturadados.vetor.Vetor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EstruturasTest {

    @Test
    void vetorInsereRecuperaRemove() {
        Vetor<Integer> vetor = new Vetor<>();
        vetor.inserir(10);
        vetor.inserir(20);
        vetor.inserir(30);
        vetor.inserirEm(1, 15);

        assertEquals(4, vetor.tamanho());
        assertEquals(15, vetor.recuperar(1));
        assertTrue(vetor.contem(20));
        assertEquals(3, vetor.indice(30));

        vetor.remover(0);
        assertEquals(3, vetor.tamanho());
        assertEquals(15, vetor.recuperar(0));
    }

    @Test
    void listaSimplesContemRemoveCorretamente() {
        ListaLigada<Integer> lista = new ListaLigada<>();
        lista.inserir(1);
        lista.inserir(2);
        lista.inserir(3);
        lista.inserirPrimeiro(0);

        assertTrue(lista.contem(2));
        assertFalse(lista.contem(99));
        assertEquals(2, lista.indice(2));

        lista.remover(0);
        assertEquals(3, lista.tamanho());
        assertEquals(1, lista.recuperar(0));
    }

    @Test
    void listaDuplaRemoveUltimo() {
        ListaDuplamenteLigada<Integer> lista = new ListaDuplamenteLigada<>();
        lista.inserir(1);
        lista.inserir(2);
        lista.inserir(3);

        assertEquals(3, lista.removerUltimo());
        assertEquals(2, lista.tamanho());
        assertEquals(2, lista.recuperar(1));
    }

    @Test
    void pilhaLifo() {
        Pilha<Integer> pilha = new Pilha<>();
        assertTrue(pilha.estaVazia());
        pilha.empilhar(1);
        pilha.empilhar(2);
        pilha.empilhar(3);

        assertEquals(3, pilha.topo());
        assertEquals(3, pilha.desempilhar());
        assertEquals(2, pilha.desempilhar());
        assertEquals(1, pilha.desempilhar());
        assertTrue(pilha.estaVazia());
    }

    @Test
    void filaFifo() {
        Fila<Integer> fila = new Fila<>();
        fila.enfileirar(1);
        fila.enfileirar(2);
        fila.enfileirar(3);

        assertEquals(1, fila.desenfileirar());
        assertEquals(2, fila.desenfileirar());
        assertEquals(3, fila.desenfileirar());
        assertTrue(fila.estaVazia());
    }

    @Test
    void conjuntoNaoAceitaDuplicados() {
        Conjunto<Integer> conjunto = new Conjunto<>();
        assertTrue(conjunto.inserir(1));
        assertFalse(conjunto.inserir(1));
        assertTrue(conjunto.inserir(2));
        assertEquals(2, conjunto.tamanho());
    }
}
