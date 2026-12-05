# Extrato compacto da rede hidrográfica (BHO6)

Arquivos gerados pelo script `gerar_extrato.py` a partir dos lotes GeoJSON brutos
do BHO6 (ANA/SNIRH), os mesmos usados pelo TCC-HidroWaze.

## Arquivos

- `nos.csv` — um nó por linha: `node_id, lon, lat` (EPSG:4674 / SIRGAS2000 geográfico).
- `arestas.csv` — um trecho por linha: `fid, origem, destino, comprimento_km`.

## Origem dos dados

| Fonte | Camada | Registros |
|-------|--------|-----------|
| ANA/SNIRH BHO6 | `main_geoft_bho6_trecho_drenagem` (trechos de drenagem) | 362.419 trechos / 362.930 nós |

## Regeneração

```bash
python gerar_extrato.py --entrada <dir_batches> --saida <dir_saida>
```

Os lotes brutos (`.geojson`) não são versionados neste repositório; este extrato é
a representação compacta necessária para o backend Java.
