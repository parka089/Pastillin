# Multi-stage Docker build for Ktor Backend using JDK 21
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x ./gradlew && ./gradlew installDist -x test --no-daemon -Pproduction

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/install/Pastillin-Backend /app
EXPOSE 8080
CMD ["/app/bin/Pastillin-Backend"]
