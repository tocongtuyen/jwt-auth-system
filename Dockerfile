# Sử dụng OpenJDK 17 làm base image
FROM eclipse-temurin:17-jdk-jammy

# Thiết lập thư mục làm việc
WORKDIR /app

# Sao chép file JAR đã build
COPY target/jwt-auth-system-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8080
EXPOSE 8080

# Chạy ứng dụng
ENTRYPOINT ["java", "-jar", "app.jar"]