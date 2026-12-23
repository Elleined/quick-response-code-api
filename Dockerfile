FROM eclipse-temurin:25-jdk-alpine
RUN apk add --no-cache tzdata && \
    ln -snf /usr/share/zoneinfo/Asia/Manila /etc/localtime && \
    echo "Asia/Manila" > /etc/timezone
WORKDIR /app
COPY build/libs/quick-response-code-api.jar ./quick-response-code-api.jar
ENTRYPOINT ["java", "-jar", "quick-response-code-api.jar"]
