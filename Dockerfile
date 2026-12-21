FROM eclipse-temurin:17-jre-noble

WORKDIR /app
COPY target/shopcalc.jar shopcalc.jar

EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-jar", "shopcalc.jar"]
