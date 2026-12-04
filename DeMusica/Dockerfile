FROM amazoncorretto:17-alpine
ARG JAR_FILE=target/demusica-tienda-1.0.0.jar
COPY ${JAR_FILE} app_demusica.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app_demusica.jar"]