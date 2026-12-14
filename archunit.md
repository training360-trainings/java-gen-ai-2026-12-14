A `HexagonalArchTest` osztály egy **ArchUnit-alapú architektúra-teszt**, amely automatikusan ellenőrzi, hogy az alkalmazás betartja-e a Hexagonal Architecture (Ports & Adapters) és a Domain-Driven Design (DDD) bizonyos strukturális szabályait.

A célja, hogy megakadályozza az architekturális határok megsértését, például:

- Különböző bounded contexte-ek nem függhetnek egymás domain rétegétől.
- A domain réteg nem függhet infrastruktúrától vagy más külső technológiáktól.
- Az application réteg nem függhet az infrastruktúrától.
- A primary és secondary adapterek nem függhetnek egymástól tiltott irányban.
- A `wire` csomag nem válhat az üzleti logika részévé.

## **1. Alapvető működés**

A teszt indulásakor az ArchUnit beolvassa a `courses` package összes production osztályát:

```
private static final JavaClasses classes = new ClassFileImporter()
    .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
    .importPackages(ROOT_PACKAGE);
```

Ezután megkeresi azokat a package-eket, amelyek `@BusinessContext` vagy `@SharedKernel` annotációval vannak megjelölve.

Ezekből dinamikusan állítja össze az ellenőrzésekhez szükséges package-mintákat.

**Fontos:** az egyes bounded contexteket és shared kerneleket nem kell kézzel felsorolni, a teszt automatikusan felismeri őket a `package-info.java` fájlok alapján.

## **2. Bounded Context ellenőrzések**

A `BoundedContexts` nested osztály három szabályt ellenőriz.

### **2.1. Különböző bounded contexte-ek domainjei nem függhetnek egymástól**

```
shouldNotDependOnOtherBoundedContextDomains()
```

Egy bounded context és egy shared kernel nem hivatkozhat más bounded context domain osztályaira.

Például:

- `courses.orders` domainje nem függhet a `courses.customers.domain` osztályaitól.
- A `courses.customers` domainje nem függhet a `courses.orders.domain` osztályaitól.
- A shared kernel domainje sem függhet más bounded context domainjétől.

A teszt indoklása szerint a contexte-ek csak a saját kontextusukon belül, illetve shared kerneleken keresztül kapcsolódhatnak egymáshoz.

### **2.2. Minden bounded context hexagonális architektúrát követ**

```
shouldBeAnHexagonalArchitecture()
```

Minden bounded contexten belül a következő rétegeket definiálja:

| Réteg                | Package                      |
| -------------------- | ---------------------------- |
| Domain models        | `domain..`                   |
| Domain services      | `domain..`                   |
| Application services | `application..`              |
| Primary adapters     | `infrastructure.primary..`   |
| Secondary adapters   | `infrastructure.secondary..` |

A rétegek közötti függőségeket korlátozza:

- Az application service réteget csak a primary adapterek érhetik el.
- A primary adaptereket más rétegek nem érhetik el.
- A secondary adaptereket más rétegek nem érhetik el.

A `withOptionalLayers(true)` lehetővé teszi, hogy egy adott bounded contextből valamelyik réteg hiányozzon.

**Megjegyzés:** a `domain models` és `domain services` ugyanarra a package-re mutat, tehát a teszt jelenlegi formájában nem különbözteti meg ezt a két domain alréteget.

### **2.3. Java primary adapterek csak secondary adapterekből hívhatók**

```
primaryJavaAdaptersShouldOnlyBeCalledFromSecondaries()
```

Azokat a primary adaptereket vizsgálja, amelyek:

- `@Component` annotációval vagy annak meta-annotációjával rendelkeznek.
- A nevük `Java` előtaggal kezdődik.

Ezeket kizárólag secondary adapterek hívhatják.

Ez egy speciális konvenció a bounded contexte-ek közötti kommunikációra: az egyik context secondary adaptere a másik context Java primary adapterén keresztül kommunikál.

## **3. Domain réteg ellenőrzése**

A `Domain` nested osztály egy szabályt tartalmaz:

```
shouldNotDependOnOutside()
```

A domain réteg kizárólag az alábbiakra támaszkodhat:

- Más domain package-ekre.
- A Java standard library osztályaira (`java..`).
- Meghatározott technikai segédkönyvtárakra:
  - Apache Commons
  - jMolecules
  - JSpecify
  - SLF4J
  - NullAway annotations
- A felismert shared kernelekre.

Minden más külső függőség tiltott.

**Cél:** a domain réteg maradjon technológiafüggetlen, és az üzleti logikát ne szennyezzék infrastruktúra-specifikus függőségek.

## **4. Application réteg ellenőrzése**

```
shouldNotDependOnInfrastructure()
```

Az application réteg nem függhet az infrastruktúra rétegtől.

Például nem használhat közvetlenül:

- Repository implementációkat.
- Adatbázis-hozzáférési osztályokat.
- REST adaptereket.
- Külső rendszerekkel kommunikáló implementációkat.

Ezzel biztosítja, hogy az application réteg a domainre és az absztrakciókra támaszkodjon, ne azok technikai implementációira.

## **5. Primary adapterek ellenőrzése**

A `Primary` nested osztály két szabályt tartalmaz.

**5.1. Primary adapter nem függhet secondary adaptertől**

```
shouldNotDependOnSecondary()
```

A bejövő adapterek nem hivatkozhatnak közvetlenül a kimenő adapterekre.

Például egy REST Controller nem használhat közvetlenül adatbázis-repository implementációt.

**5.2. Controller osztályok nem lehetnek public láthatóságúak**

```
shouldNotHavePublicControllers()
```

Minden `@Controller` annotációval vagy meta-annotációval rendelkező osztály esetén tiltja a `public` láthatóságot.

Ez egy projekt-specifikus konvenció, amely korlátozza a controller osztályok külső elérhetőségét.

## **6. Secondary adapterek ellenőrzése**

A `Secondary` nested osztály két szabályt tartalmaz.

**6.1. Secondary adapter nem függhet az application rétegtől**

```
shouldNotDependOnApplication()
```

Ez biztosítja, hogy a kimenő adapterek ne közvetlenül az application service-eket használják.

**6.2. Secondary adapter nem függhet saját contextjének primary adapterétől**

```
shouldNotDependOnSameContextPrimary()
```

Például az `orders` context secondary adaptere nem hivatkozhat az `orders` context primary adapterére.

Ez megakadályozza a saját bounded contexten belüli körkörös adapterkapcsolatokat.

## **7. Shared Kernel ellenőrzése**

```
topLevelSharedPackageShouldOnlyContainSharedKernels()
```

A `courses.shared` package közvetlen szintjén található `package-info.java` fájloknak `@SharedKernel` annotációval kell rendelkezniük, kivéve az engedélyezett alstruktúrákat:

- `domain`
- `application`
- `infrastructure`

A cél, hogy a shared package-ben ne jelenjenek meg véletlenszerű, nem deklarált modulok, és minden shared kernel explicit módon legyen megjelölve.

## **8. Wire réteg ellenőrzése**

A `Wire` nested osztály három szabályt ellenőriz.

### **8.1. A wire nem függhet bounded contextektől**

```
shouldNotDependOnBoundedContexts()
```

A `courses.wire` package nem hivatkozhat sem bounded context, sem azokhoz tartozó shared kernel package-ek osztályaira.

### **8.2. A bounded contexte-ek és shared kernelek nem függhetnek a wire-tól**

```
boundedContextsAndSharedKernelsShouldNotDependOnWire()
```

A függőség iránya tehát egyik oldalról sem megengedett.

### **8.3. A wire package osztályai nem lehetnek public láthatóságúak**

```
shouldNotHavePublicClasses()
```

A `courses.wire` package-ben található osztályok nem lehetnek `public` láthatóságúak.

A `wire` így egy belső konfigurációs vagy összekötő rétegként működik, amely nem válik az üzleti modulok publikus részévé.

## **9. Összefoglaló – milyen architektúrát kényszerít ki?**

| Terület                        | Ellenőrzött szabály                                        |
| ------------------------------ | ---------------------------------------------------------- |
| Bounded Context                | Nem függhet más context domainjétől                        |
| Bounded Context                | Hexagonális architektúrát követ                            |
| Contextek közötti kommunikáció | Java primary adaptert csak secondary adapter hívhat        |
| Domain                         | Csak engedélyezett függőségeket használhat                 |
| Application                    | Nem függhet infrastruktúrától                              |
| Primary adapter                | Nem függhet secondary adaptertől                           |
| Primary adapter                | Controller nem lehet public                                |
| Secondary adapter              | Nem függhet application rétegtől                           |
| Secondary adapter              | Nem függhet saját primary adapterétől                      |
| Shared Kernel                  | Explicit módon deklarált struktúrát követ                  |
| Wire                           | Nem függhet üzleti moduloktól, és azok sem függhetnek tőle |
| Wire                           | Nem tartalmazhat public osztályokat                        |

### **Végső konklúzió**

A `HexagonalArchTest` nem üzleti funkcionalitást tesztel, hanem **az alkalmazás architekturális integritását védi**.

A legfontosabb céljai:

1. **DDD szabályok betartatása:** a bounded contexte-ek és shared kernelek megfelelő izolációja.
2. **Hexagonális architektúra kikényszerítése:** a domain és application réteg függetlensége az infrastruktúrától.
3. **Függőségi irányok szabályozása:** a primary és secondary adapterek közötti helyes kapcsolatok fenntartása.
4. **Moduláris monolit védelme:** a különálló üzleti modulok közötti nem kívánt függőségek megakadályozása.
5. **Konvenciók automatizált ellenőrzése:** package-struktúrák, annotációk és osztályláthatóság ellenőrzése.

**Röviden:** ez az osztály egyfajta automatikus architekturális védőháló. Ha egy fejlesztő olyan kódot ír, amely megsérti a projekt által meghatározott DDD- vagy hexagonális architektúra szabályokat, a megfelelő ArchUnit-teszt elbukik, és jelzi a problémát.