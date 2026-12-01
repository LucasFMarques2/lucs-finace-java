# Imagem do backend para o Render (ou qualquer lugar que rode Docker).
#
# JAVA_VERSION precisa ser igual ou maior que o <java.version> do pom.xml.
# O IntelliJ do projeto está com o JDK 26; se o pom usar 21 ou 25, também funciona.
ARG JAVA_VERSION=26

# ---------- build ----------
FROM eclipse-temurin:${JAVA_VERSION}-jdk AS build
WORKDIR /app

# baixa as dependências primeiro (fica em cache enquanto o pom não muda)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src/ src/
RUN ./mvnw -q -B -DskipTests package && cp target/*.jar app.jar

# ---------- runtime ----------
FROM eclipse-temurin:${JAVA_VERSION}-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar

# o plano grátis do Render tem 512 MB: limita o heap para não estourar a memória
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Xss512k"

# o Render informa a porta pela variável PORT (o application.properties já lê ela)
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
