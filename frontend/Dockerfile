# syntax=docker/dockerfile:1
FROM node:24-alpine AS build
WORKDIR /build
COPY package*.json ./
RUN --mount=type=cache,id=registration-lab-npm,target=/root/.npm npm ci --no-audit --no-fund
COPY . .
ENV VITE_USERS_URL=/api/v1 VITE_NOTIFICATIONS_URL=/api/v1
RUN npm run build

FROM nginxinc/nginx-unprivileged:1.28-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html
EXPOSE 8080
