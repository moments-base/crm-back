# ==========================================
# 1단계: Gradle 빌드 환경 (Java 26 JDK)
# ==========================================
FROM openjdk:26-ea-jdk-slim AS builder

WORKDIR /app

# Gradle Wrapper 및 설정 파일 복사
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# Gradle wrapper 실행 권한 부여
RUN chmod +x ./gradlew

# 소스코드 복사 및 Jar 빌드 (테스트 제외)
COPY src src
RUN ./gradlew clean bootJar -x test --no-daemon

# ==========================================
# 2단계: 경량 런타임 환경 (Java 26 Slim)
# ==========================================
FROM openjdk:26-ea-jdk-slim AS runner

WORKDIR /app

# 타임존 설정 (KST)
ENV TZ=Asia/Seoul
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 보안을 위한 비루트 사용자 생성
RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

# 빌드된 JAR 파일 복사
COPY --from=builder /app/build/libs/*.jar app.jar

# 기본 서버 포트
EXPOSE 8080

# JVM 메모리 최적화 및 실행 옵션
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]