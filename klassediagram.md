# Designklassediagram - Delfinen

```mermaid
classDiagram
    class Main {
        +main(String[] args)$
    }
    class UserInterface {
        -Club club
        -FileHandler fileHandler
        -Scanner scanner
        +start()
        -chairmanMenu()
        -treasurerMenu()
        -coachMenu()
        -createMember()
        -showMembers()
        -showFees()
        -registerPayment()
        -showArrears()
        -showTeams()
        -registerTrainingTime()
        -registerCompetitionResult()
        -showSwimmerResults()
        -showTopFive()
    }
    class FileHandler {
        -Path membersFile
        -Path trainingFile
        -Path competitionFile
        +load(Club club) List~String~
        +save(Club club)
    }
    class Club {
        -List~Member~ members
        +createMember(...) Member
        +addMember(Member member)
        +findMember(int number) Optional~Member~
        +findCompetitiveSwimmer(int number) Optional~CompetitiveSwimmer~
        +calculateExpectedFees(LocalDate date) int
        +getMembersInArrears() List~Member~
        +getTeam(boolean junior, LocalDate date) List~CompetitiveSwimmer~
        +getTopFive(Discipline d, boolean junior, LocalDate date) List~RankingEntry~
        +getNextMemberNumber() int
    }
    class Member {
        -int memberNumber
        -String name
        -LocalDate birthDate
        -Membership membership
        -ActivityType activityType
        -boolean paid
        +getAge(LocalDate date) int
        +isJunior(LocalDate date) boolean
        +calculateFee(LocalDate date) int
        +registerPayment()
        +hasPaid() boolean
    }
    class CompetitiveSwimmer {
        -Set~Discipline~ disciplines
        -List~TrainingResult~ trainingResults
        -List~CompetitionResult~ competitionResults
        +isActiveIn(Discipline d) boolean
        +registerTrainingTime(Discipline d, int time, LocalDate date) boolean
        +addCompetitionResult(CompetitionResult result)
        +getBestTraining(Discipline d) Optional~TrainingResult~
    }
    class TrainingResult {
        -Discipline discipline
        -int timeHundredths
        -LocalDate date
    }
    class CompetitionResult {
        -String competition
        -LocalDate date
        -Discipline discipline
        -int placement
        -int timeHundredths
    }
    class RankingEntry {
        CompetitiveSwimmer swimmer
        TrainingResult result
    }
    class SwimTime {
        +parse(String text)$ int
        +format(int hundredths)$ String
    }
    class Discipline {
        <<enumeration>>
        BUTTERFLY
        CRAWL
        BACKCRAWL
        BREASTSTROKE
    }
    class Membership {
        <<enumeration>>
        ACTIVE
        PASSIVE
    }
    class ActivityType {
        <<enumeration>>
        NONE
        EXERCISER
        COMPETITIVE
    }

    Main --> UserInterface
    Main --> FileHandler
    UserInterface --> Club
    UserInterface --> FileHandler
    UserInterface ..> SwimTime
    FileHandler ..> Club
    Club "1" o-- "0..*" Member
    Member <|-- CompetitiveSwimmer
    Member --> Membership
    Member --> ActivityType
    CompetitiveSwimmer "1" o-- "0..*" TrainingResult
    CompetitiveSwimmer "1" o-- "0..*" CompetitionResult
    CompetitiveSwimmer --> "1..*" Discipline
    TrainingResult --> Discipline
    CompetitionResult --> Discipline
    Club ..> RankingEntry
```
