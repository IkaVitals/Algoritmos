# Deploy do HidroWaze Java

Guia do início ao fim: comprar um domínio, apontar para a VPS, subir os
containers e publicar via HTTPS.

## Arquitetura

```
Internet ──> Domínio (DNS) ──> VPS (IP público)
                                  └─> container "frontend" (nginx)
                                        ├─> serve o site (React buildado)
                                        └─> /api ──> container "backend" (Spring Boot, porta 8080)
```

- O backend carrega o grafo de `data/` (que já vai dentro da imagem Docker, em `/data`).
- O nginx (frontend) faz proxy de `/api/*` para o backend, então o frontend só precisa
  do mesmo domínio (o `VITE_API_BASE` fica vazio).

---

## 1. Comprar um domínio

Você tem duas opções principais:

| Registrador | Ideal para | Preço aprox. |
|---|---|---|
| [registro.br](https://registro.br) | `.com.br` (mais barato p/ Brasil) | ~R$ 40/ano |
| [Namecheap](https://www.namecheap.com) ou [Cloudflare Registrar](https://www.cloudflare.com/products/registrar/) | `.com`, `.net`, etc. | ~US$ 10/ano |

Recomendo o **registro.br** para um `.com.br` (ex.: `hidrowaze.com.br`) — é o mais
simples e barato para começar.

Ao registrar, você vai precisar:
- um CPF/CNPJ;
- um e-mail válido.

Depois de pago, o domínio fica no painel do registrador.

---

## 2. Apontar o domínio para a VPS (DNS)

Você precisa criar um registro **tipo A** apontando para o **IP público da VPS**.

- Exemplo: registro `app` → `200.1.2.3` faz `app.hidrowaze.com.br` acessar a VPS.
- Registro `@` (ou raiz) → faz `hidrowaze.com.br` acessar direto.

No painel do registrador:
1. Entre em "DNS" / "Zonas" / "Gerenciar domínio".
2. Crie um registro **A** com:
   - Nome: `app` (ou `@` para a raiz)
   - Valor: o IP da VPS
   - TTL: padrão (ex.: 3600)
3. Salve e aguarde a propagação (de minutos até ~1h).

> Guarde o IP público da VPS: ele aparece no painel do provedor (Hetzner, Contabo,
> DigitalOcean, Hostinger, Locaweb, etc.).

---

## 3. Preparar a VPS

Conecte-se por SSH e instale o Docker + Compose (Ubuntu/Debian):

```bash
sudo apt update
sudo apt install -y docker.io docker-compose-plugin
sudo systemctl enable --now docker
sudo usermod -aG docker $USER   # depois: saia e entre de novo no SSH
```

Confirme:

```bash
docker --version
docker compose version
```

Libere as portas **80** (HTTP) e **443** (HTTPS) no firewall:

```bash
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
```

(Se o provedor tiver firewall externo, libere 80/443 lá também.)

---

## 4. Subir os containers na VPS

Na pasta do projeto (ou numa pasta `~/hidrowaze`):

1. Crie o arquivo `.env` com seu usuário/repositório:

```bash
cp .env.example .env
# edite: GH_OWNER=SEU_USUARIO  GH_REPO=SEU_REPOSITORIO
```

2. Puxe e suba as imagens já publicadas pelo CI/CD no GitHub Container Registry:

```bash
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d
```

> As imagens são públicas/privadas no `ghcr.io`. Se o repositório for privado, faça
> login no GHCR primeiro (veja a seção "Atualizando" abaixo).

3. Teste abrindo `http://IP_DA_VPS` no navegador — deve aparecer o site.

---

## 5. HTTPS com Let's Encrypt (certbot)

Para o domínio funcionar com cadeado, gere um certificado SSL gratuito.

O jeito mais simples é com o **certbot em modo webroot** (sem derrubar o site):

```bash
mkdir -p certbot/www certbot/conf
```

Crie o arquivo `docker-compose.certbot.yml`:

```yaml
services:
  certbot:
    image: certbot/certbot:latest
    volumes:
      - ./certbot/www:/var/www/certbot
      - ./certbot/conf:/etc/letsencrypt
    entrypoint: >
      certbot certonly --webroot -w /var/www/certbot
      -d app.seudominio.com.br --email seu@email.com
      --agree-tos --no-eff-email
```

Adicione no `frontend` um volume e a rota do ACME challenge (edite o compose prod):

```yaml
  frontend:
    ...
    volumes:
      - ./certbot/www:/var/www/certbot:ro
      - ./certbot/conf:/etc/letsencrypt:ro
```

E no `frontend/nginx.conf` (ou um novo `nginx-https.conf`) adicione:

```nginx
location /.well-known/acme-challenge/ {
    root /var/www/certbot;
}

server {
    listen 443 ssl;
    server_name app.seudominio.com.br;

    ssl_certificate     /etc/letsencrypt/live/app.seudominio.com.br/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/app.seudominio.com.br/privkey.pem;

    # mesmo root e proxy /api do bloco HTTP
}
```

Depois, renove automaticamente com um cron:

```bash
0 3 * * * docker compose -f docker-compose.prod.yml run --rm certbot renew && \
          docker compose -f docker-compose.prod.yml exec frontend nginx -s reload
```

---

## 6. CI/CD: como as futuras alterações chegam na VPS

O workflow `.github/workflows/ci-cd.yml` faz, a cada `push` na `main`:

1. Roda os testes e o build do Maven.
2. Gera e publica as imagens `backend` e `frontend` no GHCR (tag `latest`).

Para aplicar na VPS, basta puxar a imagem nova e reiniciar:

```bash
cd ~/hidrowaze
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d
```

### (Opcional) Deploy automático via SSH

Se quiser que a VPS atualize sozinha, adicione ao workflow um job `deploy` com a
action `appleboy/ssh-action` usando segredos (`SSH_HOST`, `SSH_USER`, `SSH_KEY`).
Isso fica para depois que o pipeline básico estiver funcionando.

### Login no GHCR (se o repo for privado)

Gere um token (menu *Settings → Developer settings → Personal access tokens* com
escopo `read:packages`) e, na VPS:

```bash
echo SEU_TOKEN | docker login ghcr.io -u SEU_USUARIO --password-stdin
```
