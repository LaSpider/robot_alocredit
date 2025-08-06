# Dockerfile para Spring Boot + Selenium Headless + Chrome
# Use Java 17 slim as base
# Base con Java 17 y Windows Server Core
# Base de Windows Server con Java
FROM eclipse-temurin:17-jre-focal

# Establecer variables de entorno para evitar instalaciones interactivas
ENV DEBIAN_FRONTEND=noninteractive

# 1. Instalar dependencias necesarias y Google Chrome
RUN apt-get update && apt-get install -y \
    wget \
    gnupg \
    unzip \
    libgconf-2-4 \
    libnss3 \
    libxss1 \
    libappindicator1 \
    libindicator7 \
    fonts-liberation \
    libatk-bridge2.0-0 \
    libgtk-3-0 \
    libasound2 \
    --no-install-recommends && \
    wget https://dl.google.com/linux/chrome/deb/pool/main/g/google-chrome-stable/google-chrome-stable_114.0.5735.90-1_amd64.deb && \
    dpkg -i google-chrome-stable_114.0.5735.90-1_amd64.deb || apt-get -f install -y && \
    rm google-chrome-stable_114.0.5735.90-1_amd64.deb && \
    rm -rf /var/lib/apt/lists/*

# 2. Instalar el ChromeDriver correspondiente
# Encuentra la URL correcta en: https://googlechromelabs.github.io/chrome-for-testing/
# Asegúrate de que la versión coincida con la de google-chrome-stable instalada

RUN wget -q "https://storage.googleapis.com/chrome-for-testing-public/114.0.5735.90/linux64/chromedriver-linux64.zip" -O /tmp/chromedriver.zip \
    && unzip /tmp/chromedriver.zip -d /usr/bin \
    && mv /usr/bin/chromedriver-linux64/chromedriver /usr/bin/chromedriver \
    && chmod +x /usr/bin/chromedriver \
    && rm /tmp/chromedriver.zip \
    && rm -rf /usr/bin/chromedriver-linux64

# Instalar ChromeDriver


ENV PATH="/usr/local/bin:$PATH"
ENV CHROME_BIN="/usr/bin/google-chrome"
WORKDIR /app
COPY target/robot_consulta_viabilidad-0.0.1-SNAPSHOT.jar app.jar

# Construir el proyecto si es necesario (por ejemplo usando Maven)
#RUN ./mvnw clean install

# Comando para ejecutar Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
