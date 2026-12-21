FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY Main.java .
COPY foto ./foto
RUN javac Main.java
CMD ["java", "Main"]
