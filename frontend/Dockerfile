# syntax=docker/dockerfile:1

# Etapa 1: gera o build de produção do React/Vite
FROM node:20-alpine AS build
WORKDIR /app

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build

# Etapa 2: serve os arquivos estáticos com nginx e faz proxy /api -> backend
FROM nginx:1.27-alpine
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
