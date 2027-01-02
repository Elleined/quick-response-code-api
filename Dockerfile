FROM eclipse-temurin:25-jdk-alpine
RUN apk add --no-cache tzdata
ENV TZ=Asia/Manila
WORKDIR /app
COPY build/libs/quick-response-code-api.jar ./quick-response-code-api.jar
ENTRYPOINT ["java", "-jar", "quick-response-code-api.jar"]
