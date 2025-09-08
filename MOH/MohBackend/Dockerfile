FROM openjdk:17-jdk-slim AS build
#COPY pom.xml mvnw ./
#COPY .mvn .mvn
#RUN chmod +x mvnw
#RUN ./mvnw dependency:resolve
#COPY src src
#RUN ./mvnw package
ENV hasJar=TRUE		# biến đánh dấu trong target/ có file jar hay chưa
WORKDIR myapp
COPY ./ ./
RUN chmod +x mvnw
RUN ./mvnw install -DskipTests

FROM openjdk:17-jdk-slim
EXPOSE 8098
WORKDIR app
COPY ./templates /templates
COPY --from=build myapp/target/*.jar bctBackend.jar
ENTRYPOINT ["java", "-jar", "bctBackend.jar", "--spring.profiles.active=dev", "-DskipTests"]