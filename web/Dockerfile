#build docker image from already built node pkg
FROM node:22-alpine

WORKDIR /app

RUN npm install -g serve@14.2.4 \
    && addgroup -S ranjith \
    && adduser -S ranjith -G ranjith

COPY --chown=ranjith:ranjith dist ./dist

USER ranjith

EXPOSE 3002

CMD ["serve", "-s", "dist", "-l", "3002"]
