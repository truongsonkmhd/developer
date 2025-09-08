FROM openjdk:17-jdk-slim AS build

#COPY pom.xml mvnw ./
#COPY .mvn .mvn
#RUN chmod +x mvnw
#RUN ./mvnw dependency:resolve
#COPY src src
#RUN ./mvnw package
WORKDIR myapp
COPY ./ ./
RUN chmod +x mvnw
RUN ./mvnw install -DskipTests

FROM openjdk:17-jdk-slim
EXPOSE 8097
WORKDIR app
COPY ./templates /templates
COPY --from=build myapp/target/*.jar bctService.jar
ENTRYPOINT ["java", "-jar", "bctService.jar", "--spring.profiles.active=dev", "-DskipTests"]