# Deploy do HidroWaze Java

Guia do início ao fim: comprar um domínio, apontar para a VPS, subir a stack no
Docker Swarm e publicar via HTTPS (automático no Traefik).

## Arquitetura de produção

```
Internet ──> Domínio (DNS) ──> VPS (IP público)
                                  └─> Traefik (portas 80/443, HTTPS automático)
                                        └─> serviço "frontend" (nginx)
                                              ├─> serve o site (React buildado)
                                              └─> /api ──> serviço "backend" (Spring Boot)
                                                            └─> serviço "db" (PostgreSQL + PostGIS)
```

- O backend carrega o grafo de `data/` (dentro da imagem, em `/data`).
- O backend persiste as rotas calculadas no PostgreSQL/PostGIS (tabelas `rotas`,
  `rota_arestas`, `batimetria`, `embarcacoes`, criadas via Flyway).
- O Traefik gera e renova o certificado SSL (Let's Encrypt) automaticamente.

---

## 1. Comprar um domínio

| Registrador | Ideal para | Preço aprox. |
|---|---|---|
| [registro.br](https://registro.br) | `.com.br` | ~R$ 40/ano |
| [Namecheap](https://www.namecheap.com) / [Cloudflare Registrar](https://www.cloudflare.com/products/registrar/) | `.com`, `.net` | ~US$ 10/ano |

Recomendo o **registro.br** para um `.com.br` (ex.: `hidrowaze.com.br`).

---

## 2. Apontar o domínio para a VPS (DNS)

Crie um registro **tipo A** apontando para o **IP público da VPS**:

- Nome: `hidrowaze` (ou `@` para a raiz)
- Valor: IP da VPS
- TTL: padrão (ex.: 3600)

Aguarde a propagação (minutos a ~1h).

---

## 3. Preparar a VPS (Docker Swarm)

```bash
sudo apt update
sudo apt install -y docker.io docker-compose-plugin
sudo systemctl enable --now docker
sudo usermod -aG docker $USER          # saia e entre de novo no SSH

# ativa o modo Swarm (uma vez)
docker swarm init
```

Libere as portas **80** e **443** (HTTP/HTTPS):

```bash
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
```

> Esta VPS já roda Docker Swarm + Traefik (certresolver `le`, entrypoints `web` e
> `websecure`), então o passo de "instalar o Traefik" já está pronto.

---

## 4. Subir a stack

O HidroWaze usa **labels** (provider Swarm do Traefik): o serviço `frontend`
carrega as labels `traefik.*` em `stack.yml`. Isso **não altera** o arquivo do
Traefik nem o roteamento de outros projetos.

> Antes de tudo: o `traefik-dynamic.yml` está **ausente** na VPS (bug pré-existente).
> Sem ele, se o Traefik reiniciar, o formatabnt.com.br cai. O passo 4.1 restaura
> esse arquivo **idêntico** ao que já roda — não muda o formatabnt, só o salva.

### 4.1 Restaurar o `traefik-dynamic.yml` (só o formatabnt, idêntico)

```bash
mkdir -p /opt/hidrowaze/deploy/swarm
cat > /opt/hidrowaze/deploy/swarm/traefik-dynamic.yml <<'EOF'
http:
  routers:
    formatabnt:
      rule: "Host(`formatabnt.com.br`) || Host(`www.formatabnt.com.br`)"
      entryPoints: [websecure]
      service: formatabnt
      tls: { certResolver: le }
  services:
    formatabnt:
      loadBalancer:
        servers: [{ url: "http://formatador_web:80" }]
EOF
```

### 4.2 Criar a rede overlay + anexar o Traefik

```bash
docker network create -d overlay algoritmos_net
docker service update --network-add algoritmos_net traefik_traefik
```

> O `--network-add` recria o container do Traefik (breve reinício) e relê o
> `traefik-dynamic.yml` restaurado no passo 4.1.

### 4.3 Criar o Docker secret da senha do banco

```bash
printf 'SUA_SENHA_FORTE' | docker secret create algoritmos_db_password -
```

### 4.4 Ajustar o domínio na label do `stack.yml`

No `stack.yml`, troque `ika.dev.br` pelo seu domínio real.

### 4.5 Fazer o deploy

```bash
docker stack deploy -c stack.yml algoritmos
```

Acompanhe:

```bash
docker service ls | grep algoritmos
docker service logs -f algoritmos_backend
```

Pronto: `https://ika.dev.br` com cadeado.

### 4.6 Carregar a geometria dos rios (rota segue o rio, sem cortar terra)

O backend busca a geometria de cada trecho na tabela `arestas_geometria`
(criada pelo Flyway). Sem ela, a rota é desenhada em linha reta entre os nós.

1. Gere o CSV `arestas_geometria_wkt.csv` localmente:
   ```bash
   python data/gerar_extrato.py --entrada <dir_batches> --saida <saida>
   ```
   (ou use o conversor WKT). Suba o arquivo para a VPS:
   ```bash
   scp arestas_geometria_wkt.csv root@IP:/opt/hidrowaze/
   ```

2. Na VPS, rode o importador:
   ```bash
   cd /opt/hidrowaze
   ./importar_geometria.sh arestas_geometria_wkt.csv
   ```

3. Reinicie o backend e teste:
   ```bash
   docker service update --force algoritmos_backend
   ```

---

## 5. Atualizando (após novas alterações)

O CI/CD publica as imagens `backend` e `frontend` no GHCR a cada push na `main`.
Para aplicar na VPS:

```bash
docker service update --image ghcr.io/ikavitals/algoritmos/backend:latest algoritmos_backend
docker service update --image ghcr.io/ikavitals/algoritmos/frontend:latest algoritmos_frontend
```

Ou, se quiser puxar a tag nova manualmente em cada nó:

```bash
docker stack deploy -c stack.yml algoritmos
```

---

## 6. Notas sobre o banco de dados

- Engine: **PostgreSQL 16 + PostGIS** (imagem `postgis/postgis:16-3.4`).
- O schema é versionado por **Flyway** (`backend/src/main/resources/db/migration`).
- Credenciais: em produção use o **Docker secret** (`algoritmos_db_password`);
  em desenvolvimento local, use o `.env` (`POSTGRES_PASSWORD`).
- Backup rápido:

```bash
docker service ps algoritmos_db --no-trunc   # acha o nó/container
docker exec $(docker ps -q -f name=algoritmos_db) pg_dump -U hidrowaze hidrowaze > backup.sql
```

---

## 7. Login no GHCR (se o repositório for privado)

Gere um token (Settings → Developer settings → PATs, escopo `read:packages`) e:

```bash
echo SEU_TOKEN | docker login ghcr.io -u ikavitals --password-stdin
```
