# Database

## Demo database

The current backend uses a persistent local H2 database at `backend/data/scholar-connect` for immediate hackathon execution. JPA creates profile, scholarship, application, bookmark and eligibility entities through `ddl-auto=update`.

## MySQL

Use `application-mysql.properties` and set `DB_USERNAME` and `DB_PASSWORD`. The database should be named `scholar_connect`.

Start MySQL mode with:

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Never store plaintext passwords, Aadhaar numbers, or complete banking credentials in seed data.
