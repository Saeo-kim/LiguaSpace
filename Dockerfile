# ---- build stage -------------------------------------------------------------
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Dependencies first so a source-only change does not re-download them.
COPY gradle gradle
COPY gradlew gradlew
COPY settings.gradle build.gradle ./
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies -q > /dev/null 2>&1 || true

COPY src src

# Keep only the executable jar (the *-plain.jar has no nested dependencies).
RUN ./gradlew --no-daemon bootJar \
    && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} /app/app.jar \;

# ---- runtime stage -----------------------------------------------------------
FROM eclipse-temurin:21-jre

RUN groupadd --system app && useradd --system --gid app --home /app app

WORKDIR /app
COPY --from=build /app/app.jar app.jar
RUN chown -R app:app /app

USER app
EXPOSE 8080

# 512 MB free instances: pin the heap instead of letting the JVM size it from the host.
# SerialGC + C1-only keeps startup small on 1-2 vCPU.
ENV JAVA_OPTS="-Xmx320m -XX:MaxMetaspaceSize=160m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:MaxRAMPercentage=70"

CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
