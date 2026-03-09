# SoftwareArchiProject

Project for the course "Introduction to Software Architecture" at Université Côte d'Azur

## Authors 

- DITER Justin
- DI PLACIDO Bence
- CARRIBA NOSRATI Daniel

## Dependencies

- Java is required <br>
  Java version 21 is highly recommended, as the project was build and tested with Java 21

- Gradle Wrapper is included, no separate Gradle installation is required.

## Run Application

To build all subprojects use the following command:

```bash
./gradlew build
```

To run the Authentification Application use the following command:

```bash
./gradlew :auth:bootRun
```

## Run Docker 

To start all Docker containers use the following command: 

```bash
docker-compose up -d
```
