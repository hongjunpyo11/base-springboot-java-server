FROM public.ecr.aws/docker/library/amazoncorretto:21-alpine3.18-jdk as builder

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .
COPY gradle.properties .
COPY src src
RUN chmod +x ./gradlew
RUN ./gradlew clean
RUN ./gradlew bootJar

FROM public.ecr.aws/docker/library/amazoncorretto:21-alpine3.18-jdk

ARG BUILD_ENV
ENV TZ=Asia/Seoul

ENV PROFILE="-Dspring.profiles.active=${BUILD_ENV}"

WORKDIR /app

COPY --from=builder /build/libs/*.jar app.jar

# Timezone 설정
RUN apk update && apk add --no-cache tzdata
RUN cp /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

EXPOSE 8080
ENTRYPOINT java $PROFILE -jar app.jar