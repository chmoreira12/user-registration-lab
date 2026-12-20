# syntax=docker/dockerfile:1
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
# As duas imagens reaproveitam dependências, inclusive após uma falha de rede.
RUN --mount=type=cache,id=registration-lab-maven,target=/root/.m2/repository,sharing=locked \
    for attempt in 1 2 3; do \
      mvn -B -ntp -U -Dmaven.test.skip=true package && exit 0; \
      if [ "$attempt" -eq 3 ]; then exit 1; fi; \
      echo "Build falhou (tentativa $attempt/3). Nova tentativa em 5s."; sleep 5; \
    done

FROM eclipse-temurin:21-jre-jammy
# O Compose usa curl para consultar a prontidão.
# hadolint ignore=DL3008
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=container
USER 1000:1000
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
