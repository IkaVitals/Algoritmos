package br.com.hidrowaze.backend;

import br.com.hidrowaze.backend.servico.HidroWazeProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Backend de roteamento fluvial do HidroWaze.
 *
 * <p>Expõe uma API REST para calcular rotas entre cidades (ex.: Lábrea -> Manaus)
 * usando o algoritmo A* com heurística de Haversine sobre a rede hidrográfica
 * BHO6 (ANA/SNIRH), a mesma fonte de dados do TCC-HidroWaze.</p>
 */
@SpringBootApplication
@EnableConfigurationProperties(HidroWazeProperties.class)
public class HidroWazeApplication {

    public static void main(String[] args) {
        SpringApplication.run(HidroWazeApplication.class, args);
    }
}
