# JobBoost

Ett fullstackprojekt för att söka jobb via [JobTechs öppna API](https://jobsearch.api.jobtechdev.se) och hålla koll på sina ansökningar.

## Teknik
- **Backend:** Java 21, Spring Boot, Spring Data JPA, H2
- **API-dokumentation:** OpenAPI / Swagger UI (springdoc)
- **Frontend:** Angular (kommer)
- **Test:** JUnit 5, Mockito, MockMvc

## Kom igång
```bash
mvn spring-boot:run
```
Öppna sedan:

| Vad | Adress |
|---|---|
| Swagger UI – testa alla endpoints i webbläsaren | http://localhost:8080/swagger-ui.html |
| OpenAPI-specifikation (JSON) | http://localhost:8080/v3/api-docs |
| Sök annonser | http://localhost:8080/api/jobs?q=frontend |
| Sparade favoriter | http://localhost:8080/api/favorites |
| H2-konsol (JDBC URL `jdbc:h2:file:./data/jobboost`, användare `sa`, inget lösenord) | http://localhost:8080/h2-console |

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

Databasen sparas i en fil i mappen `data/`, så att favoriterna finns kvar mellan omstarter. Mappen finns i `.gitignore` eftersom den innehåller personliga data.

Eftersom all databasåtkomst går via **JPA** (`@Entity`, `JpaRepository`) är koden inte bunden till H2. Att byta databas påverkar bara beroenden och konfiguration, inte entiteter, repositories, services eller controllers.

### Plan: PostgreSQL
Nästa steg är att lägga till **PostgreSQL** som produktionslik databas:

1. **PostgreSQL via Docker Compose** – en `docker-compose.yml` som startar databasen lokalt.
2. **Spring-profiler** – `dev` med H2 (standard, inget att installera) och `prod` med PostgreSQL.
3. **Flyway-migreringar** – tabellerna definieras i versionerade SQL-filer (`V1__create_favorite.sql` …) i stället för att genereras automatiskt, och `ddl-auto` sätts till `validate`.

Målet är att projektet ska fortsätta gå att starta med ett kommando, samtidigt som det visar hur databasen hanteras i en riktig produktionsmiljö.

## API
Hela API:t är dokumenterat och går att testa i **Swagger UI** (se ovan).

| Metod | Endpoint | Beskrivning | Svar |
|---|---|---|---|
| GET | `/api/jobs?q=frontend&limit=20` | Söker annonser via JobTech | 200 |
| GET | `/api/favorites` | Listar sparade annonser | 200 |
| POST | `/api/favorites` | Sparar en annons | 201, eller 409 om den redan är sparad |
| PUT | `/api/favorites/{id}` | Ändrar status och anteckningar | 200, eller 404 |
| DELETE | `/api/favorites/{id}` | Tar bort en sparad annons | 204, eller 404 |

**Status för en ansökan:** `SAVED`, `APPLIED`, `ASSESSMENT`, `INTERVIEW`, `OFFER`, `REJECTED`.

Exempel – spara en annons:
```json
POST /api/favorites
{
  "jobId": "31808164",
  "title": "Junior mjukvaruutvecklare",
  "company": "SPAZA",
  "url": "https://arbetsformedlingen.se/platsbanken/annonser/31808164"
}
```

Exempel – uppdatera status:
```json
PUT /api/favorites/1
{
  "status": "APPLIED",
  "notes": "Skickat 5/12"
}
```

## Arkitektur
Projektet följer en lagerindelning: controllern tar emot HTTP-anropet, servicen innehåller affärslogiken och repositoryt/klienten pratar med databasen eller det externa API:t.

```
Angular  →  JobController       →  JobService       →  JobTechClient       →  JobTech API
Angular  →  FavoriteController  →  FavoriteService  →  FavoriteRepository  →  H2-databas
```

- **DTO:er** (`JobAdDto`, `CreateFavoriteRequest`, `UpdateFavoriteRequest`) bestämmer formen på data som skickas in och ut.
- **Entiteten** `Favorite` bestämmer vad som sparas i databasen.
- **Regler** (inga dubbletter, 404 om favoriten inte finns) ligger i servicen, så att de gäller oavsett vem som anropar API:t.

## Vad jag har lärt mig
*(Skriv här när projektet växer.)*
