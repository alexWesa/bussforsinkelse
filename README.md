# Bussforsinkelse

Om du har stått på et busstopp og ventet og ventet uten at tiden på tabellen går ned. Eller du kommer tidsnok, men bussen er allerede kjørt fra stoppet 
da har vi vært i samme båt. Det fikk meg til å tenke, hvor ofte er det avvik i avgangstiden til en buss. 

## Data
Jeg samler inn sanntidsdata for to lokale stoppesteder i Bergen, Gyldenpris og Gyldenpris Nord, i begge retninger.
Statistikken bygger i skrivende stund (01.januar 2027) på rundt 50 000 avganger. 

Dataen hentes av et Java-program som kaller på Entur sin API hvert 30. sekund og lagrer dette i en PostgreSQL-database. Jeg kjører innsamleren på en virtuell maskin så den kan kjøre uavbrutt.

Avvik er her målt ved forskjellen mellom når rutetabellen sier bussen skal være på stoppet, og når sanntidsdataen faktisk sier den er der.
Innstilte avganger og avganger uten sanntid er ikke med.

## Foreløpige funn

- Rundt **40%** av bussene som kommer fra sentrum er mer enn *tre minutter* forsinket! Bare **12%** mot sentrum er forsinket.
- **Linje 4** er mest forsinket, hele (ca.) 66% av avgangene mot Fyllingsdalen er mer enn *tre minutter* forsinket !!
- Mot sentrum går linje 4 ofte for tidlig, **47%** går mer enn 30 sekund før oppsatt tid ! 
- Forsinkelsene er størst i rushtiden, rundt kl. 8 og kl. 14-17.

En mulig forklaring for at det er flere forsinkelser fra sentrum er at det er mere trafikk som kan hopes opp der (har ikke undersøkt nærmere). 


## API
Et lite REST-API laget med Javalin gir statistikk som JSON


| Adresse | Beskrivelse |
|---|---|
| `GET /stoppesteder` | Stoppestedene og id-ene deres |
| `GET /forsinkelser` | Per stopp og retning |
| `GET /forsinkelser/linjer` | Per linje |
| `GET /forsinkelser/timer` | Per time i døgnet |

Alle adressene under `/forsinkelser` har disse valgfrie filtrene:

| Parameter | Betydning | Eksempel |
|---|---|---|
| `grense` | Minutter før en buss regnes som forsinket (standard 3) | `5` |
| `fraDato`, `tilDato` | Periode, begge datoer er med | `2026-12-01` |
| `stopp` | Id fra `/stoppesteder` | `NSR:StopPlace:31806` |

## Kjør prosjektet
Krever Java 21, Maven og PostgreSQL. Opprett en database, kjør `schema.sql` i den,
og sett miljøvariablene `DB_USER` og `DB_PASSWORD`.

```bash
mvn package
java -jar target/bussforsinkelse-1.0-SNAPSHOT.jar                        # innsamleren
java -cp target/bussforsinkelse-1.0-SNAPSHOT.jar no.buss.ApiServer       # API-et
```

API-et kjører på http://localhost:7070. Det kan bruke en annen database med `DB_URL`.


Jeg holder på med en frontend for å presentere dataen.

*Dataen er hentet fra sanntidsdata fra Entur.* 

