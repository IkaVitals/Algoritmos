CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE nos (
    id         VARCHAR(64) PRIMARY KEY,
    longitude  DOUBLE PRECISION NOT NULL,
    latitude   DOUBLE PRECISION NOT NULL,
    geom       GEOMETRY(Point, 4674)
);

CREATE TABLE arestas (
    fid            BIGINT PRIMARY KEY,
    origem         VARCHAR(64) NOT NULL,
    destino        VARCHAR(64) NOT NULL,
    comprimento_km DOUBLE PRECISION NOT NULL
);

CREATE TABLE batimetria (
    id                 BIGSERIAL PRIMARY KEY,
    aresta_fid         BIGINT REFERENCES arestas(fid) ON DELETE CASCADE,
    profundidade_min_m DOUBLE PRECISION,
    datum              VARCHAR(32),
    fonte              VARCHAR(128),
    observado_em       TIMESTAMPTZ
);

CREATE TABLE embarcacoes (
    id       BIGSERIAL PRIMARY KEY,
    nome     VARCHAR(128) NOT NULL,
    calado_m DOUBLE PRECISION NOT NULL
);

CREATE TABLE rotas (
    id             UUID PRIMARY KEY,
    algoritmo      VARCHAR(16) NOT NULL,
    origem         VARCHAR(64) NOT NULL,
    destino        VARCHAR(64) NOT NULL,
    distancia_km   DOUBLE PRECISION NOT NULL,
    nos_expandidos INTEGER NOT NULL,
    tempo_ms       BIGINT NOT NULL,
    tolerancia_km  DOUBLE PRECISION,
    criada_em      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE rota_arestas (
    rota_id   UUID NOT NULL REFERENCES rotas(id) ON DELETE CASCADE,
    sequencia INTEGER NOT NULL,
    node_id   VARCHAR(64) NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    latitude  DOUBLE PRECISION NOT NULL,
    PRIMARY KEY (rota_id, sequencia)
);
