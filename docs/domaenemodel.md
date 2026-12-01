# Domænemodel – Delfinen

Klubbens ord, ingen metoder, ingen datatyper.

```mermaid
classDiagram
    class Medlem {
        medlemsnummer
        navn
        fødselsdato
        aktivitetsform
        betalt
    }
    class Konkurrencesvømmer
    class Træner {
        navn
    }
    class Hold {
        navn
    }
    class Disciplin {
        navn
    }
    class Træningsresultat {
        bedste tid
        dato
    }
    class Stævneresultat {
        stævne
        dato
        placering
        tid
    }

    Medlem <|-- Konkurrencesvømmer
    Træner "1" -- "1..*" Konkurrencesvømmer : træner
    Hold "1" -- "0..*" Konkurrencesvømmer : består af
    Konkurrencesvømmer "0..*" -- "1..*" Disciplin : er aktiv i
    Konkurrencesvømmer "1" -- "0..*" Træningsresultat : har
    Konkurrencesvømmer "1" -- "0..*" Stævneresultat : har
    Træningsresultat "0..*" -- "1" Disciplin : i
    Stævneresultat "0..*" -- "1" Disciplin : i
```

## Forklaring
- **Aktivitetsform** er passiv, motionist eller konkurrencesvømmer. Kun konkurrencesvømmere har discipliner, hold, træner og resultater, derfor er de en særlig slags medlem.
- **Hold** er juniorhold (under 18) og seniorhold (18 og derover). Hvilket hold en svømmer er på, regnes ud fra fødselsdatoen.
- **Junior/senior, alder, kontingent og restance** er ikke attributter. De regnes ud fra fødselsdato, aktivitetsform og om årets kontingent er betalt.
- **Disciplin** er butterfly, crawl, rygcrawl eller brystsvømning.
- **Træningsresultat** er svømmerens bedste tid og dato i en disciplin. **Stævneresultat** har desuden stævne og placering.
- Formand og kasserer er brugere af systemet og ikke noget, klubben skal have oplysninger om, så de er ikke med.
