FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY gradle/ gradle/
COPY gradlew build.gradle.kts settings.gradle.kts ./
RUN ./gradlew dependencies --no-daemon
COPY src/ src/
RUN ./gradlew bootJar --no-daemon -x test

FROM public.ecr.aws/lambda/java:25
COPY --from=build /app/build/libs/*.jar ${LAMBDA_TASK_ROOT}/lib/app.jar
CMD ["ian.insta_clone.StreamLambdaHandler::handleRequest"]
