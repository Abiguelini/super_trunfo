# ==============================================================================
# Dockerfile (modo desenvolvimento) - Eco Super Trunfo Front-end (Fase 5)
# Build de produção com Nginx será configurado na Fase 6.
# ==============================================================================
FROM node:20-alpine

WORKDIR /app

# Prioriza IPv4 na resolução DNS e limita conexões paralelas no Docker sobre Windows/WSL2
ENV NODE_OPTIONS="--dns-result-order=ipv4first"

COPY package.json package-lock.json* ./
RUN npm install --no-audit --no-fund --maxsockets=5 --fetch-retries=5 --fetch-timeout=30000 --loglevel=warn

COPY . .

EXPOSE 5173

CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "5173"]
