FROM eclipse-temurin:21.0.1_12-jre-jammy
WORKDIR /app
COPY target/lib/ lib/
COPY target/shop.jar shop.jar
EXPOSE 8080
USER 10001
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/8080' || exit 1
ENTRYPOINT ["java", "-cp", "shop.jar:lib/*", "com.example.shop.App"]
