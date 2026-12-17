FROM gcr.io/distroless/java21-debian12:nonroot
WORKDIR /app
COPY target/lib/ lib/
COPY target/shop.jar shop.jar
USER nonroot
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "shop.jar:lib/*", "com.example.shop.App"]
