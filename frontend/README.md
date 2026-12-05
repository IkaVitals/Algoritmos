# HidroWaze Frontend

Interface web com estética **Bōsōzoku / Yakuza (Gokudō) neo-brutalista** para o
HidroWaze.

## Stack

- React 18 + Vite
- Tailwind CSS (cores/tipografia customizadas)
- Leaflet + OpenStreetMap (mapa da rota)
- Lucide Icons

## Como rodar

```bash
npm install
npm run dev
```

O dev server sobe em `http://localhost:5173` e faz proxy de `/api` para o backend
em `http://localhost:8080`. É necessário ter o backend rodando:

```bash
cd ../backend
mvn spring-boot:run
```

## O que ele mostra

1. **Estruturas de dados** — cards do framework (Vetor, listas, Pilha, Fila, Conjunto).
2. **Ordenação no framework** — bubble/selection/insertion sort executados no
   `Vetor` do framework Java via `/api/ordenacao/executar`, com animação passo a passo.
3. **Rota A\* + Haversine** — calcula a rota Lábrea → Manaus via `/api/rota` e
   desenha no mapa OpenStreetMap, exibindo distância, nós expandidos e tempo.

## Build de produção

```bash
npm run build
```

O build sai em `dist/`.
