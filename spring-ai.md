# Spring AI - 2026. december 14.

## Tematika

- Technológiai körkép
- Spring AI
- Chat completion
- RAG technika
- MCP
- Spring AI Agent

## Technológiai körkép

- [Spring AI](https://spring.io/projects/spring-ai)
- [Spring AI Community](https://github.com/spring-ai-community)
- [LangChain4j](https://docs.langchain4j.dev/)
- [Embabel Agent Framework](https://github.com/embabel/embabel-agent), Spring Framework founder Rod Johnson, based on Spring AI
- [Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent)

## Projekt létrehozása

- Project name: `java-trainings`
- Csomag: `trainings`
- Függőségek: OpenAI, Web, Lombok

## IDEA - Spring Initializr inkompatibilitás

`maven-wrapper.properties`

```conf
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.16/apache-maven-3.9.16-bin.zip
```

## Chat Client

Cél:

- Szabad szövegesen tudjon válaszolni
- Jelen esetben: még általános kérdésekre

```conf
spring.config.import=optional:classpath:application-secret.properties

spring.ai.openai.chat.options.model=gpt-5-mini
spring.ai.openai.chat.options.temperature=1
```

- `.gitignore`

```gitignore
target/
.idea/
application-secret.properties
```

- `application-secret.properties` átmásolása

```properties
spring.ai.openai.api-key=...
spring.ai.openai.project-id=...
```

```
Írj egy RestController-t, ami Chat Client API segítségével válaszol egy kérdésre!
Írj hozzá egy példa kérést is egy http fájlba!
```

## RAG betöltés

Cél:

- Saját dokumentumainkat figyelembe véve válaszoljon
- Jelen esetben: ismerje a tanfolyamok kódjait, leírását, tematikáját

* Be kell tenni azokat is a kontextusba
* Költséges az összes dokumentumunkat a kontextusba tenni (token)
* A kérdéshez kapcsolódó dokumentumokat kell csak átadni
* Embedding: az a folyamat, mely során egy modell számok sorozatává, azaz vektorrá alakítja
* A vektor a térben egy irányt és nagyságot jelent (több dimenzió)
* A vektorok közötti távolság azt mutatja meg, hogy a jelentésük mennyire hasonló

- Input könyvtár átmásolása

- Adatbázis indítása

```shell
docker run -d -e POSTGRES_DB=trainings -e POSTGRES_USER=trainings -e POSTGRES_PASSWORD=trainings -p 5432:5432 --name trainings-postgres pgvector/pgvector:1.0.0-pg19
```

Függőségek:

- PostgreSQL Driver
- PGvector Vector Database

`application.properties`

```conf
spring.datasource.url=jdbc:postgresql://localhost:5432/trainings-postgres
spring.datasource.username=trainings
spring.datasource.password=trainings

spring.ai.vectorstore.pgvector.initialize-schema=true
```

```
Írj egy olyan Spring component beant, mely betölti az input könyvtárban lévő md fájlok tartalmát a vector adatbázisba, és az alkalmazás indításkor
  elindul. Egyszerű szövegként kezeld, ne használj MarkdownDocumentReader-t!
```

- Megnézni az adatbázisban
- `MarkdownIngestor` kikapcsolása

## RAG használata a Chat Clientben

```
Módosítsd úgy a ChatController-t, hogy a ChatClient használja a RAG adatbázist!
```

- `spring-ai-vector-store-advisor`

```
Melyik oktatás szól a Spring AI-ról?
```

## Tool létrehozása

- Cél:

- Saját rendszerből származó élő adatokat szeretnénk használni
- Jelen esetben: képzések indulásának az időpontja

```
Hozz létre egy service-t egy metódussal, mely a képzés kódja alapján visszaad egy random dátumot, hogy mikor lesz legközelebb, és loggolja a hívást!
```

```
Igen, kösd rá toolként a ChatControllerre
```

```
Mikor lesz a következő Spring AI-ról szóló képzés?
```

```
spring.ai.openai.chat.reasoning-effort=none
```

## MCP server létrehozása

- [Model Context Protocol (MCP)](https://modelcontextprotocol.io/introduction)
- Client - server model
- Host: amely hívja az MCP servereket
- JSON-RPC 2.0-ra épül
- Transport
  - Stdio
  - SSE (deprecated)
  - Streamable HTTP (leváltotta az SSE-t), JSON-RPC 2.0, HTTP POST, optional Server-Sent Events (SSE) streams for server-to-client communication

Miben más, mint a REST?

- Stateful (context)
- Kétirányú

- Olyan MCP szerver implementálása, amely kód alapján visszaadja az induló tanfolyamokat

```
Hozz létre a SchedulingService-t használó MCP servert!
```

```
mcp add --transport http java-schedulings http://localhost:8081/mcp
```

## Claude CLI integráció

```
/mcp
```

```
claude mcp remove java-schedulings
```

## MCP server használata

```
A TrainingScheduleService tool helyett a http://localhost:8081/mcp-n lévő mcp servert használd!
```

## Spring AI Agent

```
Hozz létre egy Spring AI Agent Agent bean-t, mely kap egy String-et, és megállapítja, hogy szerepel-e benne megrendeléssel kapcsolatos kérdés, és a megrendelés számát is kiolvassa.
```

```
Kösd be a ChatControllerbe, és naplózd ki a hívás eredményét, másra nem kell felhasználni!
```

```
Mikor lesz a következő Spring AI-ról szóló képzés? Ugyanis van egy 202600001 számú megrendelésem.
```

```
Mi a 202600001 számú megrendelésem státusza?
```

## Subagents

https://github.com/danvega/vegacon-program-committee/blob/main/src/main/java/dev/danvega/committee/ProgramCommittee.java
