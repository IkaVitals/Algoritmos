#!/usr/bin/env python3
"""
Gerador do extrato compacto da rede hidrografica (BHO6 / ANA-SNIRH) para o backend Java.

Le os lotes GeoJSON brutos baixados pelo TCC-HidroWaze
(data/raw/bho6/amazonas/bho6_am_inventory_*/batches/*.geojson) e produz dois CSVs:

  nos.csv       -> node_id, lon, lat
  arestas.csv   -> fid, origem, destino, comprimento_km

Regras:
  * Coordenadas em EPSG:4674 (SIRGAS2000 geografico), longitude/latitude.
  * Um "no" corresponde a um vertice de extremidade de trecho (noorigem/nodestino).
  * comprimento_km usa o campo oficial `nucomptrec` (km); quando ausente, cai para
    a distancia de Haversine entre as extremidades.
  * O grafo e tratado como NAO direcionado no backend (navegacao nos dois sentidos),
    entao cada trecho vira uma aresta com peso em km.

Uso:
  python gerar_extrato.py --entrada <dir_batches> [--saida <dir_saida>]
"""

from __future__ import annotations

import argparse
import json
import math
from pathlib import Path

RAIO_TERRA_KM = 6371.0088


def haversine_km(lon1: float, lat1: float, lon2: float, lat2: float) -> float:
    lon1, lat1, lon2, lat2 = map(math.radians, (lon1, lat1, lon2, lat2))
    dlon = lon2 - lon1
    dlat = lat2 - lat1
    value = math.sin(dlat / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin(dlon / 2) ** 2
    return RAIO_TERRA_KM * 2 * math.asin(math.sqrt(value))


def extrair_lotes(dir_entrada: Path, dir_saida: Path) -> tuple[int, int]:
    """Retorna (total_trechos, total_nos)."""
    lotes = sorted(dir_entrada.glob("*.geojson"))
    if not lotes:
        raise SystemExit(f"Nenhum *.geojson encontrado em {dir_entrada}")

    nos: dict[str, tuple[float, float]] = {}
    total_trechos = 0

    with open(dir_saida / "arestas.csv", "w", encoding="utf-8", newline="") as f_arestas:
        f_arestas.write("fid,origem,destino,comprimento_km\n")
        for i, lote in enumerate(lotes, 1):
            with open(lote, "r", encoding="utf-8") as fh:
                dados = json.load(fh)
            for feature in dados.get("features", []):
                props = feature.get("properties", {})
                fid = props.get("fid")
                origem = props.get("noorigem")
                destino = props.get("nodestino")
                if origem is None or destino is None:
                    continue

                geometria = feature.get("geometry") or {}
                coords = geometria.get("coordinates") or []
                if len(coords) < 2:
                    continue

                lon_o, lat_o = coords[0][0], coords[0][1]
                lon_d, lat_d = coords[-1][0], coords[-1][1]

                origem_s = str(origem)
                destino_s = str(destino)
                nos.setdefault(origem_s, (lon_o, lat_o))
                nos.setdefault(destino_s, (lon_d, lat_d))

                comprimento = props.get("nucomptrec")
                if comprimento is None or comprimento <= 0:
                    comprimento = haversine_km(lon_o, lat_o, lon_d, lat_d)

                f_arestas.write(f"{fid},{origem_s},{destino_s},{comprimento}\n")
                total_trechos += 1

            if i % 50 == 0:
                print(f"  processados {i}/{len(lotes)} lotes ...")

    with open(dir_saida / "nos.csv", "w", encoding="utf-8", newline="") as f_nos:
        f_nos.write("node_id,lon,lat\n")
        for node_id, (lon, lat) in nos.items():
            f_nos.write(f"{node_id},{lon},{lat}\n")

    return total_trechos, len(nos)


def main() -> None:
    parser = argparse.ArgumentParser(description="Gera extrato compacto da rede BHO6.")
    parser.add_argument(
        "--entrada",
        required=True,
        help="Diretorio com os lotes *.geojson brutos (ex.: .../batches).",
    )
    parser.add_argument(
        "--saida",
        default=".",
        help="Diretorio de saida para nos.csv e arestas.csv (padrao: diretorio atual).",
    )
    args = parser.parse_args()

    dir_entrada = Path(args.entrada)
    dir_saida = Path(args.saida)
    dir_saida.mkdir(parents=True, exist_ok=True)

    print(f"Entrada: {dir_entrada}")
    print(f"Saida:   {dir_saida}")
    total_trechos, total_nos = extrair_lotes(dir_entrada, dir_saida)
    print(f"Concluido: {total_trechos} trechos e {total_nos} nos unicos.")


if __name__ == "__main__":
    main()
