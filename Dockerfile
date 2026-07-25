FROM eclipse-temurin:17-jdk AS build

WORKDIR /app

COPY src ./src

RUN mkdir -p out && \
    javac -encoding UTF-8 -d out \
        src/engerek/*.java \
        src/engerek/ast/*.java \
        src/engerek/ast/expressions/*.java \
        src/engerek/ast/statements/*.java \
        src/engerek/interpreter/*.java \
        src/engerek/ui/*.java && \
    mkdir -p out/engerek/ui && \
    cp src/engerek/ui/index.html out/engerek/ui/index.html && \
    cp src/engerek/ui/logo.png out/engerek/ui/logo.png

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/out ./out

ENV ENGEREK_HOST=0.0.0.0
ENV ENGEREK_OPEN_BROWSER=false

EXPOSE 8080

CMD ["java", "-cp", "out", "engerek.Engerek"]
