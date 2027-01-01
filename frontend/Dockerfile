# Conteneur du front JavaScript : Nginx avec les pages CSR, les scripts, le CSS et les images
FROM nginx:1.28-alpine
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY src/main/resources/static /usr/share/nginx/html
EXPOSE 80
