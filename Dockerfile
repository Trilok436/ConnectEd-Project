# Stage 1: Build executable Spring Boot WAR
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Extract WAR (avoids Tomcat JarWarResourceSet NPE on nested WAR jars in Spring Boot 3.4)
# and include src/main/webapp so Tomcat serves all JSPs, CSS, JS, and assets.
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/target/*.war app.war
RUN java -Djarmode=tools -jar app.war extract --destination /app/extracted && rm app.war
COPY --from=build /app/src/main/webapp /app/extracted/src/main/webapp
WORKDIR /app/extracted
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.war"]
