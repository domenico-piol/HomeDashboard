FROM fedora-minimal:latest

RUN dnf install wol httpie jq -y

WORKDIR /app/
COPY target/HomeDashboard-*-runner /app/homedashboard
RUN chmod 775 /app

EXPOSE 8080

CMD ["./homedashboard", "-Dquarkus.http.host=0.0.0.0"]
