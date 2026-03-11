FROM amazoncorretto:17
WORKDIR /app
COPY company-service/target/company-service-1.0.0.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
