package br.com.hidrowaze.backend.servico;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configurações externas do backend (prefixo {@code hidrowaze}).
 *
 * @param diretorioDados diretório contendo nos.csv e arestas.csv
 * @param cidades        cidades disponíveis para roteamento por nome
 */
@ConfigurationProperties(prefix = "hidrowaze")
public record HidroWazeProperties(String diretorioDados, List<Cidade> cidades) {
}
