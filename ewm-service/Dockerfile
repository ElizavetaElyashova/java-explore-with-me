FROM eclipse-temurin:21-jre-jammy
VOLUME /tmp
ARG JAR_FILE=ewm-service/target/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar /app.jar"]