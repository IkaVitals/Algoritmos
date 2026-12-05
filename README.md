# HidroWaze Java

Monorepo com duas partes:

1. **`framework-estrutura-dados`** — estruturas de dados implementadas do zero
   em Java (Vetor, Lista Ligada, Lista Duplamente Ligada, Pilha, Fila, Conjunto),
   criadas originalmente para entender melhor Java e estruturas de dados.
2. **`backend`** — API REST (Spring Boot) de roteamento fluvial que calcula rotas
   com **A*** usando **Haversine** como heurística e simplifica a geometria com
   **Douglas-Peucker**, sobre a mesma rede hidrográfica (BHO6 / ANA-SNIRH)
   utilizada no TCC-HidroWaze.

> A rota de exemplo vai de **Lábrea** (Rio Purus) até **Manaus**.

## Estrutura

```
hidrowaze-java/
├── pom.xml                        # agregador Maven
├── framework-estrutura-dados/     # framework de estruturas de dados (Maven)
├── backend/                       # backend Spring Boot (A* + Haversine + ordenação)
├── frontend/                      # React + Vite + Tailwind + Leaflet (visual Bōsōzoku/Yakuza)
└── data/
    ├── nos.csv                    # nós da rede (node_id, lon, lat)
    ├── arestas.csv                # trechos (fid, origem, destino, comprimento_km)
    └── gerar_extrato.py           # script que regenera o extrato a partir dos GeoJSON BHO6
```

## Pré-requisitos

- Java 21
- Maven 3.9+

## Como compilar

```bash
mvn -q clean install
```

## Como rodar o backend

A partir da pasta `backend/` (o caminho `../data` aponta para o extrato):

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/cidades` | Lista as cidades disponíveis |
| GET | `/api/info` | Quantidade de nós e arestas carregados |
| GET | `/api/rota?origem=Labrea&destino=Manaus&algoritmo=astar&tolerancia=1.0` | Rota entre cidades |
| GET | `/api/rota/coordenadas?lon1=..&lat1=..&lon2=..&lat2=..&tolerancia=1.0` | Rota entre coordenadas |
| POST | `/api/ordenacao/executar` | Ordena um vetor no framework e devolve o passo a passo |

`algoritmo` (rota) aceita `astar` (padrão) ou `dijkstra`. O corpo do
`/api/ordenacao/executar` é `{"algoritmo": "bubble|selection|insertion", "elementos": [...]}`.

`tolerancia` (rota) é a tolerância em km do **Douglas-Peucker**, aplicado após a
busca para simplificar a polilinha devolvida. A resposta inclui `caminho`
(completo) e `caminhoSimplificado` (após a simplificação).

### Exemplo

```bash
curl "http://localhost:8080/api/rota?origem=Labrea&destino=Manaus&algoritmo=astar"
```

Resposta (resumida):

```json
{
  "algoritmo": "A*",
  "origem": "1011329",
  "destino": "348945",
  "distanciaKm": 1524.38,
  "nosExpandidos": 11620,
  "tempoMs": 28,
  "caminho": [ { "id": "1011329", "longitude": -64.80, "latitude": -7.26 }, "..." ]
}
```

## Como rodar o framework de estruturas de dados

```bash
cd framework-estrutura-dados
mvn -q exec:java
```

Ou apenas execute os testes:

```bash
mvn test
```

## Como rodar o frontend

```bash
cd frontend
npm install
npm run dev
```

O frontend sobe em `http://localhost:5173` e, em desenvolvimento, faz proxy de
`/api` para o backend em `http://localhost:8080` (rode o backend primeiro).

Para gerar o build de produção:

```bash
npm run build
```

## Regenerar o extrato de dados

O extrato (`nos.csv` e `arestas.csv`) foi gerado a partir dos lotes GeoJSON brutos
do BHO6 (não versionados, ~498 MB). Para regenerar:

```bash
python data/gerar_extrato.py \
  --entrada "CAMINHO/.../bho6_am_inventory_.../batches" \
  --saida data
```
