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
