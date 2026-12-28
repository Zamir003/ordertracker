# Mərhələ 1: JAR-ın yığılması. Bu mərhələ son image-ə daxil olmur
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

# Kitabxanalar koddan əvvəl yüklənir: yalnız kod dəyişəndə Docker onları keşdən götürür
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh mvnw -B dependency:go-offline

# Testlərə Docker lazımdır (Testcontainers), ona görə burada yox, build-dən əvvəl ayrıca işlədilir
COPY src/main src/main
RUN sh mvnw -B package -DskipTests

# Mərhələ 2: yalnız JRE və hazır JAR
FROM eclipse-temurin:21-jre
WORKDIR /app

# Tətbiq root ilə işləmir, hücum olsa zərər məhdud qalır
RUN useradd --system --no-create-home --shell /usr/sbin/nologin app
COPY --from=build /build/target/*.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
