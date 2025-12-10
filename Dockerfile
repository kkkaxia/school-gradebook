# Używamy oficjalnego obrazu Javy 17 (lekka wersja Alpine)
FROM eclipse-temurin:17-jdk-alpine

# Dodajemy zmienną wskazującą na plik .jar (nazwa z pom.xml + wersja)
ARG JAR_FILE=target/e-dziennik-1.0.0.jar

# Kopiujemy nasz zbudowany plik .jar do wnętrza kontenera pod nazwą app.jar
COPY ${JAR_FILE} app.jar

# Komenda, która uruchomi aplikację wewnątrz kontenera
ENTRYPOINT ["java","-jar","/app.jar"]