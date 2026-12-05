#!/usr/bin/env python3
"""
Gerador do extrato compacto da rede hidrografica (BHO6 / ANA-SNIRH) para o backend Java.

Le os lotes GeoJSON brutos baixados pelo TCC-HidroWaze
(data/raw/bho6/amazonas/bho6_am_inventory_*/batches/*.geojson) e produz tres CSVs:

  nos.csv                  -> node_id, lon, lat
  arestas.csv              -> fid, origem, destino, comprimento_km
  arestas_geometria.csv    -> fid, lon, lat (polilinha simplificada; cada linha e um ponto)

Regras:
  * Coordenadas em EPSG:4674 (SIRGAS2000 geografico), longitude/latitude.
  * Um "no" corresponde a um vertice de extremidade de trecho (noorigem/nodestino).
  * comprimento_km usa o campo oficial `nucomptrec` (km); quando ausente, cai para
    a distancia de Haversine entre as extremidades.
  * A geometria de cada trecho e simplificada com Douglas-Peucker (tolerancia em
    graus, padrao 0.003 ~= 333 m) para reduzir o volume sem perder a forma do rio.
  * O grafo e tratado como NAO direcionado no backend (navegacao nos dois sentidos).

Uso:
  python gerar_extrato.py --entrada <dir_batches> [--saida <dir_saida>] [--tolerancia 0.003]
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


def distancia_perpendicular(p: tuple[float, float], a: tuple[float, float], b: tuple[float, float]) -> float:
    """Distancia perpendicular (planar, em graus) do ponto p ao segmento a-b."""
    dx = b[0] - a[0]
    dy = b[1] - a[1]
    if dx == 0.0 and dy == 0.0:
        return math.hypot(p[0] - a[0], p[1] - a[1])
    num = abs(dx * (a[1] - p[1]) - (a[0] - p[0]) * dy)
    return num / math.hypot(dx, dy)


def douglas_peucker(pontos: list[tuple[float, float]], tolerancia: float) -> list[tuple[float, float]]:
    if len(pontos) <= 2:
        return pontos
    maior = 0.0
    indice = 0
    a, b = pontos[0], pontos[-1]
    for i in range(1, len(pontos) - 1):
        d = distancia_perpendicular(pontos[i], a, b)
        if d > maior:
            maior = d
            indice = i
    if maior > tolerancia:
        esquerda = douglas_peucker(pontos[: indice + 1], tolerancia)
        direita = douglas_peucker(pontos[indice:], tolerancia)
        return esquerda[:-1] + direita
    return [a, b]


def extrair_lotes(dir_entrada: Path, dir_saida: Path, tolerancia: float) -> tuple[int, int, int]:
    """Retorna (total_trechos, total_nos, total_pontos_geometria)."""
    lotes = sorted(dir_entrada.glob("*.geojson"))
    if not lotes:
        raise SystemExit(f"Nenhum *.geojson encontrado em {dir_entrada}")

    nos: dict[str, tuple[float, float]] = {}
    total_trechos = 0
    total_pontos = 0

    with open(dir_saida / "arestas.csv", "w", encoding="utf-8", newline="") as f_arestas, \
         open(dir_saida / "arestas_geometria.csv", "w", encoding="utf-8", newline="") as f_geom:
        f_arestas.write("fid,origem,destino,comprimento_km\n")
        f_geom.write("fid,lon,lat\n")
        for i, lote in enumerate(lotes, 1):
            with open(lote, "r", encoding="utf-8") as fh:
                dados = json.load(fh)
            for feature in dados.get("features", []):
                props = feature.get("properties", {})
                fid = props.get("fid")
                origem = props.get("noorigem")
                destino = props.get("nodestino")
                if origem is None or destino is None or fid is None:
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

                pontos = [(c[0], c[1]) for c in coords]
                simplificado = douglas_peucker(pontos, tolerancia)
                for lon, lat in simplificado:
                    f_geom.write(f"{fid},{lon},{lat}\n")
                    total_pontos += 1

            if i % 20 == 0:
                print(f"  processados {i}/{len(lotes)} lotes ...")

    with open(dir_saida / "nos.csv", "w", encoding="utf-8", newline="") as f_nos:
        f_nos.write("node_id,lon,lat\n")
        for node_id, (lon, lat) in nos.items():
            f_nos.write(f"{node_id},{lon},{lat}\n")

    return total_trechos, len(nos), total_pontos


def main() -> None:
    parser = argparse.ArgumentParser(description="Gera extrato compacto da rede BHO6.")
    parser.add_argument("--entrada", required=True, help="Diretorio com os lotes *.geojson brutos.")
    parser.add_argument("--saida", default=".", help="Diretorio de saida (padrao: diretorio atual).")
    parser.add_argument("--tolerancia", type=float, default=0.003,
                        help="Tolerancia (graus) do Douglas-Peucker na geometria (padrao 0.003).")
    args = parser.parse_args()

    dir_entrada = Path(args.entrada)
    dir_saida = Path(args.saida)
    dir_saida.mkdir(parents=True, exist_ok=True)

    print(f"Entrada: {dir_entrada}")
    print(f"Saida:   {dir_saida}")
    print(f"Tolerancia geometria: {args.tolerancia} graus")
    total_trechos, total_nos, total_pontos = extrair_lotes(dir_entrada, dir_saida, args.tolerancia)
    print(f"Concluido: {total_trechos} trechos, {total_nos} nos unicos, {total_pontos} pontos de geometria.")


if __name__ == "__main__":
    main()
