FROM quay.io/fedora/fedora-minimal:latest

WORKDIR /app/
COPY target/HomeDashboard-*-runner /app/homedashboard
RUN chmod 775 /app

EXPOSE 8080

CMD ["./homedashboard", "-Dquarkus.http.host=0.0.0.0"]
