# Etapa 1: compila el proyecto con Maven y el JDK 17
FROM maven:3.9-eclipse-temurin-17 AS compilacion
# Carpeta de trabajo dentro del contenedor de compilación
WORKDIR /app
# Se copia primero el pom para que Docker reutilice las dependencias descargadas si no cambian
COPY pom.xml .
# Se copia el código fuente
COPY src ./src
# Genera el WAR ejecutable; las pruebas se ejecutan antes, en local, con mvn clean test
RUN mvn -B -ntp -DskipTests clean package

# Etapa 2: imagen final, solo con el JRE 17 para que pese menos
FROM eclipse-temurin:17-jre
# Carpeta de trabajo de la aplicación
WORKDIR /app
# Usuario sin privilegios: si alguien vulnerara la aplicación no tendría permisos de administrador en el contenedor
RUN groupadd --system orvian && useradd --system --gid orvian orvian
# Copia solo el WAR generado en la etapa anterior
COPY --from=compilacion /app/target/orvian-api.war app.war
# Activa el perfil de producción: la configuración llega por variables de entorno
ENV SPRING_PROFILES_ACTIVE=prod
# La aplicación corre con el usuario sin privilegios
USER orvian
# Puerto por defecto; en Render se toma de la variable PORT
EXPOSE 8080
# Arranca la aplicación; limita la memoria de la JVM al 70 %, usa el recolector más liviano y el compilador rápido (arranca antes con poca CPU), pensado para el plan gratuito
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-jar", "app.war"]
