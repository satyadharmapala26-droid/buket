FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN javac Server.java
CMD ["java", "Server"]
