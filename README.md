# JobBoost

Ett fullstackprojekt för att söka jobb via [JobTechs öppna API](https://jobsearch.api.jobtechdev.se) och hålla koll på sina ansökningar.

## Teknik
- **Backend:** Java 21, Spring Boot, Spring Data JPA, H2
- **Frontend:** Angular (kommer)
- **Test:** JUnit 5, Mockito, MockMvc

## Kom igång
```bash
mvn spring-boot:run
```
Öppna sedan http://localhost:8080/api/jobs?q=frontend

Kör testerna:
```bash
mvn test
```

## Databas

### Varför H2 just nu?
Projektet använder **H2**, en databas som körs inuti applikationen. Det är ett medvetet val i det här skedet:

- **Inget att installera** – den som klonar repot kan köra `mvn spring-boot:run` direkt, utan Docker eller en separat databasserver.
- **Snabba och enkla tester** – testerna kör mot en ren databas varje gång.
- **Fokus på det viktiga först** – domänmodell, REST API, tester och CI.

Eftersom all databasåtkomst går via **JPA** (`@Entity`, `JpaRepository`) är koden inte bunden till H2. Att byta databas påverkar bara beroenden och konfiguration, inte entiteter, repositories, services eller controllers.

### Plan: PostgreSQL
Nästa steg är att lägga till **PostgreSQL** som produktionslik databas:

1. **PostgreSQL via Docker Compose** – en `docker-compose.yml` som startar databasen lokalt.
2. **Spring-profiler** – `dev` med H2 (standard, inget att installera) och `prod` med PostgreSQL.
3. **Flyway-migreringar** – tabellerna definieras i versionerade SQL-filer (`V1__create_favorite.sql` …) i stället för att genereras automatiskt, och `ddl-auto` sätts till `validate`.

Målet är att projektet ska fortsätta gå att starta med ett kommando, samtidigt som det visar hur databasen hanteras i en riktig produktionsmiljö.

## API
| Metod | Endpoint | Beskrivning |
|---|---|---|
| GET | `/api/jobs?q=frontend&limit=20` | Söker annonser via JobTech |
| GET | `/api/favorites` | *(kommer)* |
| POST | `/api/favorites` | *(kommer)* |
| PUT | `/api/favorites/{id}` | *(kommer)* |
| DELETE | `/api/favorites/{id}` | *(kommer)* |

## Arkitektur
```
Angular  →  JobController  →  JobService  →  JobTechClient  →  JobTech API
                                   ↓
                           FavoriteRepository (H2)
```

## Vad jag har lärt mig
*(Skriv här när projektet växer.)*
