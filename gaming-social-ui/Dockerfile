# ─────────────────────────────────────────────
# Stage 1 — Build the Vue app with Vite
# ─────────────────────────────────────────────
FROM node:20-alpine AS builder

WORKDIR /build

# Copy manifests first — Docker caches this layer until they change
COPY package.json package-lock.json* ./

# Install all deps (including devDependencies needed for the build)
RUN npm install 

# Copy source and build
COPY . .
RUN npm install
RUN npm run build
# Output is in /build/dist

# ─────────────────────────────────────────────
# Stage 2 — Serve with nginx
# ─────────────────────────────────────────────
FROM nginx:1.27-alpine AS runtime

# Remove the default nginx welcome page
RUN rm -rf /usr/share/nginx/html/*

# Copy built assets from stage 1
COPY --from=builder /build/dist /usr/share/nginx/html

# Copy our custom nginx config
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
