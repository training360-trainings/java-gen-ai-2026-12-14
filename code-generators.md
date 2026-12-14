## Érdekesség

- Datadog egy felhőalapú informatikai monitoring- és megfigyelőrendszer (observability platform)
    - Versenytársak: Dynatrace, New Relic, stb.
- [Datadog Report December 2026 State of Java](https://www.datadoghq.com/state-of-java/)

## Kódgenerálás áttekintés

- Forráskód
- Bájtkód

## Bájtkód

- ASM - alacsony szintű megoldás
- CGLIB - ASM-re épül
- Spring átcsomagolva tartalmazza a CGLIB-et
- Javassist
- Byte Buddy
- The Java Class-File API was introduced in JEP-484 as part of Java 24

## Class-File API példa

```java
var system = of("java.lang", "System");
var printStream = of("java.io", "PrintStream");

ClassFile.of().buildTo(
    Path.of("Echo.class"),
    of("demo", "Echo"),
    classBuilder -> classBuilder
        .withMethodBody(
            "main",
            MethodTypeDesc.of(CD_void, CD_String.arrayType()),
            ACC_PUBLIC | ACC_STATIC,
            codeBuilder -> codeBuilder
                .getstatic(system, "out", printStream)
                .aload(codeBuilder.parameterSlot(0))
                .iconst_0()
                .aaload()
                .invokevirtual(printStream, "println", MethodTypeDesc.of(CD_void, CD_String))
                .return_()));
```

## Meghívása MethodHandles használatával

```java
byte[] bytes = Files.readAllBytes(Path.of("Echo.class"));
var lookup = MethodHandles.lookup().defineHiddenClass(bytes, true);

var main = lookup.findStatic(
        lookup.lookupClass(),
        "main",
        MethodType.methodType(void.class, String[].class));

main.invokeExact(new String[] { "hello" });
```

## Egyéb bájtkód generálások

- Lombok
- JPA Hibernate/Eclipse

## Forráskód generátorok

- JPA schema generation (SQL)
- JPA static Metamodel generation (Java)
- [Hibernate reverse engineering](https://docs.hibernate.org/orm/7.4/userguide/html_single/#tooling-reveng): entity, DTO
- JPA Buddy - IDE plugin
- OpenAPI Generator - OpenAPI leírásból Java forráskód
- Protocol Buffers (protoc), Avro
- MapStruct

## Alkalmazás generátorok

- Spring Initializr
- JHipster, JHipster Lite, Seed4J

## JHipster vs. JHipster Lite vs. Seed4J

- Teljes stack
- Angular, React, Vue
- Monolit, microservice

JHipster -> JHipster Lite -> Seed4J

- JHipster - mindent kiválasztasz az elején, Seed4J - egyesével adsz hozzá, és veszel el
- JHipster - háromrétegű architektúra, Seed4J - hexagonal architectúra
- JHipster: JDL

## JHipster megoldás

https://start.jhipster.tech/

- Weben nem lehet olyan projektet, ahol nincs web, de parancssoriban igen    
- Kell hozzá Node, ugyanis JavaScript alapú megoldás
    - Yeomanra épít, mely egy JavaScript alapú language agnostic generic scaffolding system
- Sandbox: [Multipass](https://canonical.com/multipass)

```shell
choco install multipass
```

```shell
multipass launch --name jhipster --cpus 2 --memory 4G --disk 20G
```

- Próbáltam default beállításokkal, CPU, memória, disk sem volt elég
- Claude Code
- Telepítés: sdkman, Java 25 with Sdkman, [NVM](https://www.nvmnode.com/), Node with NVM (Node Version Manager), JHipster with NPM (Node Package Manager)

```
✔ What is the base name of your application? mentoring
✔ Which *type* of application would you like to create? Monolithic application (recommended for simple projects)
✔ What is your default Java package name? mentoring
✔ Would you like to use Maven or Gradle for building the backend? Maven
✔ Do you want to make it reactive with Spring WebFlux? No
✔ Which *type* of authentication would you like to use? JWT authentication (stateless, with a token)
✔ Besides JUnit, which testing frameworks would you like to use? Cucumber
✔ Which *type* of database would you like to use? SQL (H2, PostgreSQL, MySQL, MariaDB, Oracle, MSSQL)
✔ Which *production* database would you like to use? PostgreSQL
✔ Which *development* database would you like to use? PostgreSQL (requires Docker or manually configured database)
✔ Which cache do you want to use? (Spring cache abstraction) No cache - Warning, when using an SQL database, this will disable the Hibe
rnate 2nd level cache!
✔ Which other technologies would you like to use?
✔ Which *framework* would you like to use for the client? No client
✔ Would you like to enable internationalization support? No
✔ Please choose the native language of the application English
```

- Kulcsgenerálás, publikus kulcs feltöltése
- VS Code Remote-SSH: Connect to Host...

[JDL](https://start.jhipster.tech/jdl-studio/)

## JHipster review

- Generált `README.md`
- Függőségek
    - Spring Data JPA
    - Liquibase
    - OAuth 2 Resource Server
    - MapStruct        
    - Nincs Lombok
- Tesztelés
    - *Service - adatbázissal
    - *Resource, *Controller - adatbázissal
- Fejlesztési folyamat
    - Testcontainers
    - ArchUnit
    - CheckStyle, pár szabállyal
    - Maven Enforcer
    - Maven Spotless Plugin - automatikus formázás
    - SonarQube, előre beállított szabályok
    - [modernizer-maven-plugin](https://github.com/gaul/modernizer-maven-plugin): detects uses of legacy APIs which modern Java versions supersede
    - [Development Containers](https://containers.dev/)
    - [Husky](https://typicode.github.io/husky/) - commit hooks
- Production ready 
    - Google JIB (Nincs `Dockerfile`, nem a Spring default Buildpack)
    - [JHipster Control Center](https://www.jhipster.tech/jhipster-control-center/)
    - Docker Compose: PostgreSQL, JHipster Control Center, SonarQube, Prometheus, Grafana (előre konfigurált integráció)   
    - ci-cd sub-generator ???
- Feature-ök (forrással)
    - Logging aspect - fejlesztéskor service/repo hívások naplózása
    - `@EnableAsync`
    - `CRLFLogConverter` - prevent attackers from forging log entries by submitting input containing CRLF characters
    - `@EnableJpaAuditing`, `AbstractAuditingEntity` `@MappedSuperclass` abstract ősosztály
    - Jackson config, formatter
    - `ExceptionTranslator`
    - DTO-k class-ok
    - Security
        - `SecurityUtils` gyakran használt metódusok
        - Saját felhasználókezelés, `User`, `Authority` entitás
        - REST végpontok        
        - JWT
        - Actuator - hibás bejelentkezési próbálkozások számlálása
        - E-mail küldés        
    - I18N

JDL

- A database table
- A Liquibase change set
- A JPA Entity
- A Spring Data JPA Repository
- A Spring MVC REST Controller, which has the basic CRUD operations
- An Angular router, a component and a service
- An HTML view
- Integration tests, to validate everything works as expected
- Performance tests, to see if everything works smoothly

```plain
entity Employee {
	name String
	salary Long
}

entity Address {
	city String
}

relationship OneToMany {
	Employee to Address{employee}
}
```

```shell
jhipster jdl ./employee.jdl --json-only
```

```plain
✔ Overwrite src/main/resources/config/liquibase/master.xml? overwrite
    force src/main/resources/config/liquibase/master.xml
    force ../.yo-rc-global.json
    force .jhipster/Employee.json
    force .yo-rc.json
    force .jhipster/Address.json
   create src/test/java/mentoring/domain/EmployeeTest.java
   create src/test/java/mentoring/domain/EmployeeAsserts.java
   create src/test/java/mentoring/domain/AddressTestSamples.java
   create src/main/java/mentoring/repository/AddressRepository.java
   create src/test/java/mentoring/web/rest/AddressResourceIT.java
   create src/test/java/mentoring/domain/AddressAsserts.java
   create src/main/java/mentoring/domain/Employee.java
   create src/main/java/mentoring/domain/Address.java
   create src/main/java/mentoring/repository/EmployeeRepository.java
   create src/test/java/mentoring/domain/AddressTest.java
   create src/main/java/mentoring/web/rest/AddressResource.java
   create src/test/java/mentoring/web/rest/EmployeeResourceIT.java
   create src/test/java/mentoring/domain/EmployeeTestSamples.java
   create src/main/java/mentoring/web/rest/EmployeeResource.java
```

- `EmployeeResource`: közvetlenül injektálja a repo-t, entitást ad vissza közvetlenül

```
dto Employee, Address with mapstruct
```

- Behozza a service réteget, de a controller hivatkozik repository-ra is

- id long, sequence alapján
- `addAddress` stb. metódusok
- `hashCode`: https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
- `EmployeeRepository` rajta `@Repository` annotáció
- `EmployeeResource`
    - létrehozásnál ne legyen kitöltve az id
    - update
        - id ki van-e töltve
        - megegyezik-e az url-ben
        - repo-t hív, hogy létezik-e az adatbázisban
    - patch metódust is létrehoz
    - `findAll` stream-mel, még a MapStruct lehetőségét sem használja ki

ArchUnit: klasszikus háromrétegű alkalmazás

```java
@ArchTest
    static final ArchRule respectsTechnicalArchitectureLayers = layeredArchitecture()
        .consideringAllDependencies()
        .layer("Config").definedBy("..config..")
        .layer("Web").definedBy("..web..")
        .optionalLayer("Service").definedBy("..service..")
        .layer("Security").definedBy("..security..")
        .optionalLayer("Persistence").definedBy("..repository..")
        .layer("Domain").definedBy("..domain..")

        .whereLayer("Config").mayNotBeAccessedByAnyLayer()
        .whereLayer("Web").mayOnlyBeAccessedByLayers("Config")
        .whereLayer("Service").mayOnlyBeAccessedByLayers("Web", "Config")
        .whereLayer("Security").mayOnlyBeAccessedByLayers("Config", "Service", "Web")
        .whereLayer("Persistence").mayOnlyBeAccessedByLayers("Service", "Security", "Web", "Config")
        .whereLayer("Domain").mayOnlyBeAccessedByLayers("Persistence", "Service", "Security", "Web", "Config")

        .ignoreDependency(belongToAnyOf(MentoringApp.class), alwaysTrue())
        .ignoreDependency(alwaysTrue(), belongToAnyOf(
            mentoring.config.Constants.class,
            mentoring.config.ApplicationProperties.class
        ));
```

CI/CD

- Jenkins, Travis, GitLab CI, Azure Pipelines, GitHub Actions, CircleCI

```shell
jhipster ci-cd
```

- Docker registry - Docker Compose
- Nexus nincs benne, csak Artifactory
- `main.yaml`
    - test, Sonar, Docker build & publish

## JHipster Lite

```shell
cd seed4j
./mvnw
```

- Minden változáskor commitolgat
- Nem tudtam modult törölni
- Létezőt meg tudott nyitni, csak idő kellett neki, nem jelezte, hogy éppen tölti

Választható:

- JWT vs. OAuth 2

```plaintext
init
 README.md
 .gitignore, .gitattributes
 .editorconfig
 Husky - pre-commit, lint commit messages, code and run tests
 JavaScript fájlok

maven-java
 junit, assertj, mockito
 maven-enforcer-plugin
   DependencyConvergence: ne legyen olyan, hogy két különböző függőség tranzitív ugyanazt húzza be más verziószámmal
   Maven, Java version
   felkonfigurálja ezt is: maven-failsafe-plugin
 
jacoco
  pom.xml-ben 60 sornyi config
  
maven-wrapper
 wrapper

application-service-hexagonal-architecture-documentation
 documentation könyvtár
   hexagonal-architecture.md
   hexagonal-flow.png
   hexagonal-global-schema.png

   Types Driven Development
   application layer, nem lehet üzleti logika, hanem portokkal kommunikáció, security, tranzakció

java-base
 csomagnév
 `SharedKernel`, `BusinessContext` annotáció csomagra
 `ExcludeFromGeneratedCodeCoverage` annotáció
 `collection` - immutable collection-ök előállítására utility metódusok, megírt tesztek, rendszernévvel prefixelve :(
 `error` - validation metódusok, megírt tesztek

dockerfile-maven
 konténerben buildel, nincs layer

nullaway
 nullability-maven-plugin a pom.xml-be
 
github-actions-maven
 github-actions.yml
 node is
 mvn verify

pagination-domain
 saját `Page` és `Pageable`, rendszernévvel prefixelve :(
 org.apache.commons:commons-lang3 a pom.xml-be

sonarqube-java-backend
 Sonar docker compose-zal indítható, tokent generál
 pom.xml-be sonar-maven-plugin, properties-maven-plugin és egy sonar-project.properties, sok szabály beállítással
 doksi

spring-boot
 `springConfigurationFormat`: `properties`
 spring-boot-starter be, teszt függőségek törölve, `spring-boot-dependencies`, nem parent
 spring-boot-maven-plugin
 spring-boot-properties-migrator - temporarily migrate properties at runtime for you, remove after migration!
 spring-boot-configuration-processor - a `@ConfigurationProperties`-hez generálja
 `<defaultGoal>spring-boot:run</defaultGoal>`
 `ApplicationStartupTraces` kiír még pár dolgot a logba, még nincs MVC, így semmit
 `logback-spring.xml`
 `@IntegrationTest` annotáció
 külön `application-test.properties`

spring-boot-devtools
 függőség, doksi, `spring.devtools.restart.enabled=false`

hexagonal-architecture-tests
 typescript, azaz csak JS keretrendszerrel

spring-boot-local-profile
 csinál egy local Spring profile-t

spring-boot-docker-compose
 spring-boot-docker-compose függőség a pom.xml-be
 mivel nincs dockerem a hoston, ezért nem indul

datasource-postgresql
 docker compose file
 postgresql, HikariCP függőség
 testcontainers-postgresql függőség
 application.properties - valamiért a Hikarit is felveszi
 loggolásokat állít

spring-boot-mvc-empty
 semmi

spring-boot-tomcat
 logs-spy függősége van: assert lehet a logra
 validation-t is felveszi függőségnek
 org.reflections függőség - 2021 óta nem fejlesztett
 `ProblemDetail` `@ControllerAdvice`
 `CorsFilter`

java-archunit
 tesztekre, equals és hashcode-ra
 `HexagonalArchTest`, lásd `archunit.md`
    Érdekességek
        Domain hivatkozhat: más domain package-ekre, `java`, shared kernel, Apache Commons, jMolecules, JSpecify, SLF4J
        Nincs use case
        Van wire

Fura: `BeanValidationErrorsHandler` a shared-ben van, a `CorsFilterConfiguration` a wire-ben

spring-boot-actuator
  függőség és pár property

liquibase
    van egy example, de ki van commentezve

jpa-postgresql
    sok property! - EZEK HASZNOSAK

git-information

spring-boot-prometheus
    nem próbáltam

jpa-pagination
    előzőleg létrehozott és a JPA-s page-ek között konvertál

openapi-contract
    openapi-maven-plugin, openapi-contract.yml generálására

spring-boot-cucumber-mvc
spring-boot-cucumber-reset
    nem próbáltam

springdoc-mvc-openapi
    főleg függőség

rest-pagination
    saját page rest oldalon, így három van, rest, domain és jpa szinten is

sample-liquibase-changelog
  kötelezően behozza: spring-boot-cucumber-mvc, spring-boot-jwt, spring-boot-cucumber-jwt-authentication, kipe-*, sample-feature, sample-liquibase-changelog, 

spring-boot-cucumber-mvc
    behoz rest-es segédmetódusokat :(

spring-boot-jwt
    role-okat hoz be

kipe-*
    ACL osztályokat hoz be
    pom.xml-t nem bántja

spring-boot-cucumber-jpa-reset
    `repositories.forEach(JpaRepository::deleteAllInBatch);`

sample-feature
    ez a lényeg, a teljes üzleti logika + Cucumber
    application, domain, infra

sample-liquibase-changelog
    egy xml

sample-jpa-persistence
    entity, Spring Data JPA repository, átnevezi az InMemoryBeerRepository-t SpringDataBeerRepository-nak

`domain` package
    `Amount` record value object
    `BeerId` record
`domain.beer` package
    `Beers` record
    `Beer` class
        nem getterek
        builder
    `BeerName`
        value object
    `BeersCreator`, `BeerToCreate` alapján
```

`RestBeerToCreate` -> `BeersResource` (controller) -> `BeerToCreate` -> `BeersApplicationService` (nincs interfész)
    -> `BeersCreator` (példányosítja, és beküldi a repo-t neki) -> `BeersRepository` (interface) ->
    `SpringDataBeersRepository` -> `JpaBeersRepository`

order oldal nincs kidolgozva

# Megállapítások

- Hexagonal architecture
- NullAway
- `HexagonalArchTest` ArchUnit test
- Domain hivatkozhat: más domain package-ekre, `java`, shared kernel, Apache Commons, jMolecules, JSpecify, SLF4J
- `application.properties` fájlban sok JPA optimalizáció
- kipe-* - ACL osztályok, `@PreAuthorize`
- sör webáruház példa
- REST-es commandokat (`Rest` prefix-szel) fordít domain commandokra (duplikáció)
- UUID id
- Nincs Spring Modulith
- Nincs az application service-nek interface
- Repo bemegy a domainbe (nem tiltott a DDD szerint, de csak indokolt esetben)
- `BeerEntity`-ket kérdez, map-peli, nincs CQRS
- Egy entitásból álló aggregate-ek
- Kimegy az entitás a controllerbe (nem tiltott, de nem ajánlott)

## Claude Code megoldás

- Aggregate-ek kialakítása tökéletes, indoklással specifikáció alapján

![Modulok](ddd_mentoring_modulok_aggregatumok.png)

- Kértem, hogy vezesse be a jMolecules használatát
- Entitások és JPA entitások ugyanazok voltak, kértem a különválasztását
- Alapból Flyway-t használ
- Alapból gondolt a `Clock`-ra
- Alapból nem csinált integrációs teszteket
- Nem idempotens az újra felvétel
- Command, Views DTO-k az application rétegben
- Testcontainers
- Nincs Lombok
- Nincs CQRS
- JPA Entity-ben `updateFrom`, mely vizsgálja a diff-et
- Domain entity-ben `restore` metódus, mely az entitás adataiból (nem a JPA entitásból!) állítja elő az entitást
- Privát konstruktor, benne az ellenőrzések

Annotációk:

- `@ApplicationModule` a modulon
- `@InterfaceLayer` és `@PrimaryAdapter` a weben
- `@PrimaryPort` a service-en
- `@AggregateRoot` és `@Entity` az entitásokon
- `@Repository` és `@SecondaryPort` a repo interfészen
- `@SecondaryAdapter` a `persistence` package-n

Tesztek:

- az application service-t `@ApplicationModuleTest` - ebből sok, de nincs REST réteg
- a controllert `@WebMvcTest` és `MockMvcTester` - csak REST réteg, kevés
- a perzisztencia adaptert `@DataJpaTest` - csak JPA, kevés
- a modulok bekötését néhány end-to-end teszt REST-en át - minden, kevés
