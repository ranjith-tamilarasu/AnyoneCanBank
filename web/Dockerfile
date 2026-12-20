FROM node:22-alpine AS build
WORKDIR /web
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM node:22-alpine
WORKDIR /web
RUN npm install -g serve
COPY --from=build /web/dist ./dist
EXPOSE 3002
CMD ["serve", "-s", "dist", "-l", "3002"]