FROM maven:3.9.9-eclipse-temurin-17 AS maven_upstream
WORKDIR /app
COPY . .

# ARGUMENTO DIDÁTICO: O --mount=type=cache salva a pasta .m2 no cache do Docker,
# evitando baixar todas as dependências novamente a cada alteração de código Java.
RUN --mount=type=cache,target=/root/.m2 mvn clean package -DskipTests

# ARGUMENTO DIDÁTICO (DevSecOps): Usamos JRE (menor superfície de ataque) e
# executamos a aplicação com usuário sem privilégios de root (Least Privilege).
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=maven_upstream /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
