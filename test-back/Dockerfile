# Etapa 1: Construcción (Build)
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

# Copiar archivos de configuración de Gradle
COPY gradle gradle
COPY gradlew .
COPY build.gradle .
COPY settings.gradle .

# Dar permisos de ejecución al wrapper
RUN chmod +x ./gradlew

# Descargar dependencias (para aprovechar la caché de Docker)
RUN ./gradlew dependencies --no-daemon

# Copiar el código fuente
COPY src src

# Construir la aplicación (saltando tests para agilizar el build en Docker,
# asumiendo que ya pasaron en el CI/CD o localmente)
RUN ./gradlew bootJar -x test --no-daemon

# Etapa 2: Ejecución (Runtime)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Crear un usuario no root por seguridad
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copiar el JAR construido desde la etapa anterior
COPY --from=builder /app/build/libs/*.jar app.jar

# Exponer el puerto 8080
EXPOSE 8080

# Comando de inicio
ENTRYPOINT ["java", "-jar", "app.jar"]
