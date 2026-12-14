# Mentoring alkalmazás

Spring Boot és Spring Modulith alapú REST API alkalmazás alkalmazottak, kurzusok és jelentkezések nyilvántartására.

## Adatbázis indítása

Az alkalmazás PostgreSQL adatbázist használ. Docker konténerben a következő paranccsal indítható:

```shell
docker run -d --name mentoring-postgres -e POSTGRES_DB=mentoring -e POSTGRES_USER=mentoring -e POSTGRES_PASSWORD=mentoring -p 5432:5432 postgres:18
```

Ha már fut valami az 5432-es porton, válassz másik portot (pl. `-p 5433:5432`), és add meg az alkalmazásnak a `DB_URL` környezeti változóban:

```shell
DB_URL=jdbc:postgresql://localhost:5433/mentoring
```

## Alkalmazás indítása

```shell
mvn spring-boot:run
```

Példa kérések a `requests.http` fájlban találhatók.
