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

O roteamento usa o **file provider** do Traefik (`traefik-dynamic.yml`), que fica
em `/opt/hidrowaze/deploy/swarm/traefik-dynamic.yml` na VPS (mesmo local já usado
pelo Traefik). Há uma cópia de referência em `deploy/traefik-dynamic.yml` neste repo.

> Importante: esse arquivo estava **ausente** na VPS. Sem ele, se o Traefik
> reiniciar, os sites existentes (ex.: formatabnt.com.br) caem. Recrie-o primeiro.

### 4.1 Recriar o `traefik-dynamic.yml` (roteamento existente + hidrowaze)

```bash
mkdir -p /opt/hidrowaze/deploy/swarm
cat > /opt/hidrowaze/deploy/swarm/traefik-dynamic.yml <<'EOF'
http:
  routers:
    formatabnt:
      rule: "Host(`formatabnt.com.br`) || Host(`www.formatabnt.com.br`)"
      entryPoints:
        - websecure
      service: formatabnt
      tls:
        certResolver: le
    hidrowaze:
      rule: "Host(`hidrowaze.SEUDOMINIO.com.br`)"
      entryPoints:
        - websecure
      service: hidrowaze
      tls:
        certResolver: le
  services:
    formatabnt:
      loadBalancer:
        servers:
          - url: "http://formatador_web:80"
    hidrowaze:
      loadBalancer:
        servers:
          - url: "http://hidrowaze_frontend:80"
EOF
```

> Troque `hidrowaze.SEUDOMINIO.com.br` pelo seu domínio real.

### 4.2 Criar a rede overlay + anexar o Traefik

```bash
docker network create -d overlay hidrowaze_net
docker service update --network-add hidrowaze_net traefik_traefik
```

> O `--network-add` recria o container do Traefik (breve reinício) e relê o
> `traefik-dynamic.yml` recriado no passo anterior.

### 4.3 Criar o Docker secret da senha do banco

```bash
printf 'SUA_SENHA_FORTE' | docker secret create hidrowaze_db_password -
```

### 4.4 Fazer o deploy

```bash
docker stack deploy -c stack.yml hidrowaze
```

Acompanhe:

```bash
docker service ls | grep hidrowaze
docker service logs -f hidrowaze_backend
```

Pronto: `https://hidrowaze.SEUDOMINIO.com.br` com cadeado.

---

## 5. Atualizando (após novas alterações)

O CI/CD publica as imagens `backend` e `frontend` no GHCR a cada push na `main`.
Para aplicar na VPS:

```bash
docker service update --image ghcr.io/ikavitals/algoritmos/backend:latest hidrowaze_backend
docker service update --image ghcr.io/ikavitals/algoritmos/frontend:latest hidrowaze_frontend
```

Ou, se quiser puxar a tag nova manualmente em cada nó:

```bash
docker stack deploy -c stack.yml hidrowaze
```

---

## 6. Notas sobre o banco de dados

- Engine: **PostgreSQL 16 + PostGIS** (imagem `postgis/postgis:16-3.4`).
- O schema é versionado por **Flyway** (`backend/src/main/resources/db/migration`).
- Credenciais: em produção use o **Docker secret** (`hidrowaze_db_password`);
  em desenvolvimento local, use o `.env` (`POSTGRES_PASSWORD`).
- Backup rápido:

```bash
docker service ps hidrowaze_db --no-trunc   # acha o nó/container
docker exec $(docker ps -q -f name=hidrowaze_db) pg_dump -U hidrowaze hidrowaze > backup.sql
```

---

## 7. Login no GHCR (se o repositório for privado)

Gere um token (Settings → Developer settings → PATs, escopo `read:packages`) e:

```bash
echo SEU_TOKEN | docker login ghcr.io -u ikavitals --password-stdin
```
