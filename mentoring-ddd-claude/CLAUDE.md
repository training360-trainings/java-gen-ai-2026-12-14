# Mentoring alkalmazás

Az üzleti követelményeket a `documentation/requirement-specification.md` fájl tartalmazza.

A forráskód nyelve legyen angol.

Az alkalmazás Spring Boot alkalmazás Spring Modulith alkalmazásával.

Adatbázis Postgresql.

Repository réteg Spring Data JPA.

A domain entitások legyenek függetlenek a perzisztenciától: a `domain` csomagban nem lehet JPA, Hibernate vagy Spring függőség.
- A domain repository technológiafüggetlen interfész a `domain` csomagban.
- A perzisztenciát modulonként egy külön adapter valósítja meg a `persistence` csomagban: saját JPA entitásokkal (pl. `CourseEntity`), Spring Data JPA repository-val, és a domain repository interfészt implementáló adapter osztállyal.
- A JPA entitások és a domain objektumok közötti leképezés az adapterben történik; a domain objektumok visszaállítására (rekonstitúció) a domain osztályok `restore` factory metódust adnak.
- Mivel a domain objektumon nincs dirty checking, az application service a módosítás után mindig hívja meg a repository `save` metódusát.

Csak REST API-t implementálj!

Két modulból álljon, az egyik tartsa nyilván az alkalmazottakat, a másik a kurzusokat és a hozzá tartozó jelentkezéseket.

A modulok kövessék a DDD elveket!

Írj példa kéréseket egy `.http` fájlba.

Nem kell jogosultságkezelés.

A DDD építőelemeket és a rétegeket jMolecules annotációkkal jelöld (`jmolecules-ddd`, `jmolecules-layered-architecture`, `jmolecules-hexagonal-architecture`):
- aggregate root: `@AggregateRoot`, az azonosító mező: `@Identity`,
- aggregate-en belüli entitás: `@org.jmolecules.ddd.annotation.Entity` (a domain osztályon; a JPA entitásokon nincs jMolecules DDD annotáció),
- value object: `@ValueObject`,
- repository: `@Repository` (`org.jmolecules.ddd.annotation`) és `@SecondaryPort`,
- application service: `@PrimaryPort`,
- rétegek a `package-info.java`-ban: `domain` – `@DomainLayer`, `application` – `@ApplicationLayer`, `web` – `@InterfaceLayer` és `@PrimaryAdapter`.
- a perzisztencia adapter csomagja (`persistence`) a `package-info.java`-ban `@SecondaryAdapter`, és szándékosan nem kap réteg annotációt: a jMolecules réteges modelljében az `@InfrastructureLayer` a legalsó réteg, amely nem függhet a domaintől, az adapter viszont (dependency inversion miatt) függ tőle.

A jMolecules szabályokat (`JMoleculesDddRules`, `JMoleculesArchitectureRules.ensureLayering()`, `JMoleculesArchitectureRules.ensureHexagonal()`) a `jmolecules-archunit` segítségével teszt ellenőrzi (`JMoleculesRulesTest`), ennek mindig zöldnek kell lennie.

Írj teszteket: a domain logikára unit teszteket, a modulstruktúrára és az architektúrára (Spring Modulith, jMolecules) ellenőrző teszteket. A domain perzisztenciafüggetlenségét ArchUnit teszt (`DomainIndependenceTest`) ellenőrzi, a JPA entitások leképezésére unit teszteket írj.

Integrációs tesztek, a hexagonális architektúra portjai és adapterei mentén (a nevük `...IntegrationTest`, hogy a Surefire futtassa):
- Application service (primary port): `@ApplicationModuleTest`, a modul önállóan indul, a másik modul publikus API-ja (pl. `EmployeeLookup`) `@MockitoBean`, az idő fix `Clock` (`@TestBean`). Az üzleti forgatókönyvek zöme itt van.
- Controller (primary adapter): `@WebMvcTest` mockolt application service-szel és `MockMvcTester`-rel; csak az adapter felelősségét teszteli: JSON-leképezés, státuszkódok, `Location` header, validáció, kivételek leképezése az exception handlerben.
- Perzisztencia adapter (secondary adapter): `@DataJpaTest` és `@AutoConfigureTestDatabase(replace = NONE)`: leképezés oda-vissza, constraintek, optimistic locking.
- End-to-end: néhány smoke teszt REST-en át (`@SpringBootTest`, `@AutoConfigureMockMvc`) a modulok bekötésére.

Az integrációs tesztek a gépen már futó PostgreSQL-t használják az `application.properties` beállításaival; ne használj Testcontainers-t (nincs Docker), se beágyazott PostgreSQL-t, se H2-t.
- Az adatbázis egyben fejlesztői adatbázis is, a tesztek nem hagyhatnak benne nyomot és nem törölhetik a meglévő adatokat.
- A tesztek teszttranzakcióban futnak (`@Transactional` vagy `@DataJpaTest`), és `@Sql("/clean-database.sql")`-lel indulnak: a táblák ürítése a teszttranzakción belül történik, így a teszt végén visszagörgetődik.
- Ha egy teszthez valódi commit kell (pl. optimistic locking), külön osztályba kerül teszttranzakció és `clean-database.sql` nélkül (`Propagation.NOT_SUPPORTED`), és csak a saját, egyedi kódú adatait hozza létre és törli.
