package br.com.hidrowaze.backend.rota;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DouglasPeuckerTest {

    @Test
    void removePontosColinearesMantendoExtremos() {
        List<NoRota> pontos = List.of(
                new NoRota("a", 0.0, 0.0),
                new NoRota("b", 1.0, 0.0),
                new NoRota("c", 2.0, 0.0),
                new NoRota("d", 3.0, 0.0),
                new NoRota("e", 4.0, 0.0)
        );
        List<NoRota> resultado = DouglasPeucker.simplificar(pontos, 1.0);
        assertEquals(2, resultado.size());
        assertEquals("a", resultado.get(0).id());
        assertEquals("e", resultado.get(1).id());
    }

    @Test
    void mantemDesvioSignificativoERemoveComToleranciaAlta() {
        // "b" fica ~55 km fora da reta a-c
        List<NoRota> pontos = List.of(
                new NoRota("a", 0.0, 0.0),
                new NoRota("b", 2.0, 0.5),
                new NoRota("c", 4.0, 0.0)
        );
        assertEquals(3, DouglasPeucker.simplificar(pontos, 1.0).size());
        assertEquals(2, DouglasPeucker.simplificar(pontos, 100.0).size());
    }

    @Test
    void listaComMenosDeTresPontosNaoMuda() {
        List<NoRota> dois = List.of(
                new NoRota("a", 0.0, 0.0),
                new NoRota("b", 1.0, 1.0)
        );
        assertEquals(2, DouglasPeucker.simplificar(dois, 0.01).size());
    }
}
