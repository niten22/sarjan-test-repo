FROM eclipse-temurin:21.0.1_12-jre-jammy
WORKDIR /app
COPY target/lib/ lib/
COPY target/shop.jar shop.jar
EXPOSE 8080
USER 10001
ENTRYPOINT ["java", "-cp", "shop.jar:lib/*", "com.example.shop.App"]
