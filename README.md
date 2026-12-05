# HidroWaze Java

Releitura em **Java** do HidroWaze (roteamento fluvial), com um **framework de
estruturas de dados** implementado do zero e um backend que calcula a rota de
exemplo **Lábrea → Manaus** sobre a rede hidrográfica do BHO6/ANA.

> Inspirado no TCC-HidroWaze (Python). Aqui, tudo foi reescrito em Java 21,
> incluindo as estruturas de dados usadas pelos algoritmos.

---

## Arquitetura

```
hidrowaze-java/ (monorepo)
├── framework-estrutura-dados/   # estruturas de dados do zero (biblioteca Maven)
├── backend/                     # API REST Spring Boot (A* + Haversine + Douglas-Peucker)
├── frontend/                    # React + Vite + Tailwind + Leaflet (mapa da rota)
└── data/                        # extrato compacto da rede (nos.csv + arestas.csv)
```

```
React (Leaflet) ──HTTP──> nginx ──/api──> Spring Boot (backend)
                                              └──> Grafo em memória (CSV) ──> A*/Dijkstra ──> Douglas-Peucker
```

---

## Módulos

### 1. `framework-estrutura-dados`

> **Por que existe:** escrevi estas estruturas **do zero, sem usar as do JDK**
> (`ArrayList`, `LinkedList`, `Stack`, `Queue`, `HashSet`), de propósito. O objetivo
> era **entender como elas funcionam por dentro** — ponteiros/encadeamento, custo de
> inserção/remoção, complexidade — e só depois aplicá-las de verdade nos algoritmos
> de roteamento (A* usa fila de prioridade) e de ordenação.

| Estrutura | Classe |
|---|---|
| Vetor dinâmico | `Vetor` |
| Lista ligada | `ListaLigada` |
| Lista duplamente ligada | `ListaDuplamenteLigada` |
| Pilha | `Pilha` |
| Fila | `Fila` |
| Conjunto | `Conjunto` |
| Ordenação | `Ordenacao` (bubble, selection, insertion com passo a passo) |

Testes em `src/test/` (JUnit 5).

### 2. `backend`

API REST (Spring Boot 3.3, Java 21) que calcula rotas fluviais com:

| Algoritmo | Papel |
|---|---|
| **A*** / **Dijkstra** | busca de menor custo no grafo |
| **Haversine** | heurística admissível (nunca o comprimento real) |
| **Douglas-Peucker** | simplificação da polilinha **após** a busca |

> Regra canônica do HidroWaze: **Haversine é heurística, nunca custo real**. O
> peso oficial das arestas é o `comprimento_km` do BHO6. O Douglas-Peucker atua
> somente na geometria final devolvida ao mapa, sem alterar custo nem endpoints.

### 3. `frontend`

Visualização em mapa (Leaflet/OpenStreetMap), com seleção de origem/destino,
escolha do algoritmo (A*/Dijkstra), tolerância do Douglas-Peucker e demo de
ordenação usando o framework.

---

## API

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/cidades` | Cidades disponíveis |
| GET | `/api/info` | Quantidade de nós/arestas carregados |
| GET | `/api/rotas` | Histórico de rotas salvas (PostgreSQL) |
| GET | `/api/rotas/{id}` | Uma rota salva (com `caminho` simplificado) |
| GET | `/api/rota?origem=Labrea&destino=Manaus&algoritmo=astar&tolerancia=1.0` | Rota entre cidades |
| GET | `/api/rota/coordenadas?lon1=..&lat1=..&lon2=..&lat2=..&tolerancia=1.0` | Rota entre coordenadas |
| POST | `/api/ordenacao/executar` | Ordena um vetor no framework (passo a passo) |

- `algoritmo`: `astar` (padrão) ou `dijkstra`.
- `tolerancia`: tolerância em **km** do Douglas-Peucker (padrão `1.0`).
- Resposta de rota contém `caminho` (completo) e `caminhoSimplificado`.

### Exemplo

```bash
curl "http://localhost:8080/api/rota?origem=Labrea&destino=Manaus&algoritmo=astar&tolerancia=1.0"
```

```json
{
  "algoritmo": "A*",
  "origem": "1011329",
  "destino": "348945",
  "distanciaKm": 1524.38,
  "nosExpandidos": 11620,
  "tempoMs": 28,
  "caminho": [ { "id": "1011329", "longitude": -64.80, "latitude": -7.26 }, "..." ],
  "caminhoSimplificado": [ { "id": "1011329", "longitude": -64.80, "latitude": -7.26 }, "..." ]
}
```

---

## Pré-requisitos

- Java 21
- Maven 3.9+
- Node 20+ (para o frontend)
- Docker + Compose (para containers)

---

## Rodando localmente

### Backend

```bash
cd backend
mvn spring-boot:run
# http://localhost:8080
```

### Frontend (dev)

```bash
cd frontend
npm install
npm run dev
# http://localhost:5173  (proxy /api -> :8080)
```

### Framework (testes + demo)

```bash
cd framework-estrutura-dados
mvn test
mvn -q exec:java   # demo Main
```

### Testes do backend

```bash
mvn -pl backend -am test
```

---

## Docker

Build e subida local (backend + frontend/nginx):

```bash
docker compose up --build
# http://localhost
```

Sobe **db** (PostgreSQL + PostGIS), **backend** e **frontend/nginx**. O `backend`
lê o grafo de `/data` (CSV) e persiste as rotas calculadas no banco. O `nginx`
(frontend) faz proxy de `/api` para o `backend`.

> Para rodar só o backend localmente (`mvn spring-boot:run`), suba o banco antes:
> `docker compose up -d db`.

---

## Deploy (VPS)

A VPS usa **Docker Swarm + Traefik** (certresolver `le`, entrypoints `web` e
`websecure`, HTTPS automático via Let's Encrypt). O passo a passo completo
(comprar domínio, apontar DNS, preparar a VPS, subir a stack e renovar SSL) está
em [`DEPLOY.md`](./DEPLOY.md).

Resumo:

```bash
# na VPS
docker stack deploy -c stack.yml hidrowaze
```

O CI/CD publica as imagens `backend` e `frontend` no GitHub Container Registry
(GHCR) a cada push na `main`; a VPS só precisa de `docker stack deploy`/pull.

---

## CI/CD

`.github/workflows/ci-cd.yml`:

1. **build-test** — `mvn clean install` (compila e roda os testes do framework e
   do backend) em todo push/PR.
2. **docker** — gera e publica as imagens `backend` e `frontend` no GHCR (tags
   `latest`, `sha` e `v*`).

---

## Variáveis de ambiente / segredos

Configuração via `.env` (copie de `.env.example`) e Docker secrets no Swarm.

| Variável | Descrição |
|---|---|
| `HIDROWAZE_DATA_DIR` | diretório com `nos.csv`/`arestas.csv` (dentro do container: `/data`) |
| `HIDROWAZE_DB_URL` / `HIDROWAZE_DB_USER` / `HIDROWAZE_DB_PASSWORD` | conexão do backend com o PostgreSQL |
| `POSTGRES_USER` / `POSTGRES_PASSWORD` / `POSTGRES_DB` | credenciais do serviço PostGIS (compose) |
| `HTTP_PORT` | porta externa do frontend/nginx |

> Nunca versionar `.env` — ele já está no `.gitignore`.

---

## Regenerar o extrato de dados

`nos.csv` e `arestas.csv` foram gerados a partir dos lotes GeoJSON brutos do
BHO6 (não versionados). Para regenerar:

```bash
python data/gerar_extrato.py --entrada <dir_batches> --saida data
```

---

## Roadmap

- [x] A* / Dijkstra com Haversine
- [x] Douglas-Peucker
- [x] Docker + CI/CD (GHCR)
- [x] Persistência em banco de dados (PostgreSQL + PostGIS, Flyway)
- [ ] Batimetria e profundidade disponível por trecho (rotemamento condicionado ao calado)
- [ ] Perfis de embarcação (calado) integrados ao cálculo de rota
