#!/usr/bin/env bash
# Carrega a geometria dos trechos (arestas_geometria_wkt.csv) no PostGIS.
#
# Uso (na VPS):
#   ./importar_geometria.sh /opt/hidrowaze/arestas_geometria_wkt.csv
#
# Requisitos:
#   - A stack "algoritmos" ja esta no ar (a tabela arestas_geometria e criada
#     pelo Flyway quando o backend inicia).
#   - O arquivo CSV tem colunas: fid,wkt  (LINESTRING em WKT, EPSG:4674).
set -euo pipefail

CSV="${1:-arestas_geometria_wkt.csv}"
DB_SERVICE="algoritmos_db"

if [ ! -f "$CSV" ]; then
  echo "Arquivo nao encontrado: $CSV" >&2
  exit 1
fi

CONTAINER=$(docker ps -q -f "name=${DB_SERVICE}" | head -n1)
if [ -z "$CONTAINER" ]; then
  echo "Container '${DB_SERVICE}' nao encontrado. A stack esta no ar?" >&2
  exit 1
fi

echo "Copiando $CSV para o container ${DB_SERVICE} ..."
docker cp "$CSV" "$CONTAINER:/tmp/geometria.csv"

echo "Importando para o PostGIS ..."
docker exec -i "$CONTAINER" psql -U hidrowaze -d hidrowaze <<'SQL'
CREATE TABLE IF NOT EXISTS arestas_geometria_tmp (fid bigint, wkt text);
TRUNCATE arestas_geometria_tmp;
\copy arestas_geometria_tmp FROM '/tmp/geometria.csv' WITH (FORMAT csv, HEADER)
INSERT INTO arestas_geometria (fid, geom)
SELECT fid, ST_GeomFromText(wkt, 4674) FROM arestas_geometria_tmp
ON CONFLICT (fid) DO UPDATE SET geom = EXCLUDED.geom;
DROP TABLE arestas_geometria_tmp;
SQL

echo "Geometria importada com sucesso."
