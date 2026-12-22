FROM eclipse-temurin:11-jre

LABEL org.opencontainers.image.title="RS2"
LABEL org.opencontainers.image.description="RS2 578 Server"
LABEL org.opencontainers.image.source="https://gitlab.com/single-player/rs2"
LABEL org.opencontainers.image.licenses="AGPL-3.0"

WORKDIR /app

EXPOSE 43595

ENTRYPOINT ["java", "-Xms512m", "-Xmx2g", "-jar"]
CMD ["target/Server-1.0.0-jar-with-dependencies.jar"]
