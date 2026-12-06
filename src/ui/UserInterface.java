package ui;

import data.FileHandler;
import domain.ActivityType;
import domain.Club;
import domain.CompetitionResult;
import domain.CompetitiveSwimmer;
import domain.Discipline;
import domain.Member;
import domain.Membership;
import domain.RankingEntry;
import domain.SwimTime;
import domain.TrainingResult;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

public class UserInterface {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Club club;
    private final FileHandler fileHandler;
    private final Scanner scanner = new Scanner(System.in);

    public UserInterface(Club club, FileHandler fileHandler) {
        this.club = club;
        this.fileHandler = fileHandler;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== Svømmeklubben Delfinen ===");
            System.out.println("1. Formand");
            System.out.println("2. Kasserer");
            System.out.println("3. Træner");
            System.out.println("0. Afslut");
            switch (readInt("Vælg: ")) {
                case 1 -> chairmanMenu();
                case 2 -> treasurerMenu();
                case 3 -> coachMenu();
                case 0 -> running = false;
                default -> System.out.println("Ukendt valg.");
            }
        }
        save();
        System.out.println("Farvel!");
    }

    // ---------- Chairman ----------

    private void chairmanMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Formand ---");
            System.out.println("1. Opret medlem");
            System.out.println("2. Vis alle medlemmer");
            System.out.println("0. Tilbage");
            switch (readInt("Vælg: ")) {
                case 1 -> createMember();
                case 2 -> showMembers();
                case 0 -> back = true;
                default -> System.out.println("Ukendt valg.");
            }
        }
    }

    private void createMember() {
        String name = readText("Navn: ");
        LocalDate birthDate = readDate("Fødselsdato (dd-mm-åååå): ");
        Membership membership = readInt("Medlemskab (1 = aktivt, 2 = passivt): ") == 2
                ? Membership.PASSIVE : Membership.ACTIVE;
        ActivityType activityType = ActivityType.NONE;
        Set<Discipline> disciplines = EnumSet.noneOf(Discipline.class);
        if (membership == Membership.ACTIVE) {
            activityType = readInt("Type (1 = motionist, 2 = konkurrencesvømmer): ") == 2
                    ? ActivityType.COMPETITIVE : ActivityType.EXERCISER;
            if (activityType == ActivityType.COMPETITIVE) {
                disciplines = readDisciplines();
            }
        }
        try {
            Member member = club.createMember(name, birthDate, membership, activityType, disciplines, LocalDate.now());
            save();
            System.out.println("Medlem oprettet med medlemsnummer " + member.getMemberNumber() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Fejl: " + e.getMessage());
        }
    }

    private Set<Discipline> readDisciplines() {
        Discipline[] all = Discipline.values();
        while (true) {
            System.out.println("Vælg discipliner (skriv numre adskilt af komma, fx 1,2):");
            for (int i = 0; i < all.length; i++) {
                System.out.println((i + 1) + ". " + all[i].getDisplayName());
            }
            Set<Discipline> chosen = EnumSet.noneOf(Discipline.class);
            boolean valid = true;
            for (String part : readText("Discipliner: ").split(",")) {
                try {
                    int index = Integer.parseInt(part.trim());
                    if (index < 1 || index > all.length) {
                        valid = false;
                    } else {
                        chosen.add(all[index - 1]);
                    }
                } catch (NumberFormatException e) {
                    valid = false;
                }
            }
            if (valid && !chosen.isEmpty()) {
                return chosen;
            }
            System.out.println("Vælg mindst én gyldig disciplin.");
        }
    }

    private void showMembers() {
        List<Member> members = club.getMembers();
        if (members.isEmpty()) {
            System.out.println("Der er ingen medlemmer.");
            return;
        }
        LocalDate today = LocalDate.now();
        System.out.printf("%-6s %-24s %-5s %-8s %s%n", "Nr.", "Navn", "Alder", "Gruppe", "Aktivitetsform");
        for (Member member : members) {
            System.out.printf("%-6d %-24s %-5d %-8s %s%n",
                    member.getMemberNumber(), member.getName(), member.getAge(today),
                    member.isJunior(today) ? "Junior" : "Senior",
                    member.getActivityType().getDisplayName());
        }
    }

    // ---------- Treasurer ----------

    private void treasurerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Kasserer ---");
            System.out.println("1. Vis kontingent for alle medlemmer");
            System.out.println("2. Vis forventet samlet indbetaling");
            System.out.println("3. Registrer betaling");
            System.out.println("4. Vis medlemmer i restance");
            System.out.println("0. Tilbage");
            switch (readInt("Vælg: ")) {
                case 1 -> showFees();
                case 2 -> System.out.println("Forventet samlet indbetaling: "
                        + club.calculateExpectedFees(LocalDate.now()) + " kr.");
                case 3 -> registerPayment();
                case 4 -> showArrears();
                case 0 -> back = true;
                default -> System.out.println("Ukendt valg.");
            }
        }
    }

    private void showFees() {
        LocalDate today = LocalDate.now();
        if (club.getMembers().isEmpty()) {
            System.out.println("Der er ingen medlemmer.");
            return;
        }
        System.out.printf("%-6s %-24s %s%n", "Nr.", "Navn", "Kontingent");
        for (Member member : club.getMembers()) {
            System.out.printf("%-6d %-24s %d kr.%n",
                    member.getMemberNumber(), member.getName(), member.calculateFee(today));
        }
    }

    private void registerPayment() {
        int number = readInt("Medlemsnummer: ");
        Optional<Member> member = club.findMember(number);
        if (member.isEmpty()) {
            System.out.println("Medlemsnummer " + number + " findes ikke.");
        } else if (member.get().hasPaid()) {
            System.out.println(member.get().getName() + " har allerede betalt.");
        } else {
            member.get().registerPayment();
            save();
            System.out.println("Betaling registreret for " + member.get().getName() + ".");
        }
    }

    private void showArrears() {
        List<Member> arrears = club.getMembersInArrears();
        if (arrears.isEmpty()) {
            System.out.println("Ingen medlemmer er i restance.");
            return;
        }
        LocalDate today = LocalDate.now();
        System.out.printf("%-6s %-24s %s%n", "Nr.", "Navn", "Skylder");
        for (Member member : arrears) {
            System.out.printf("%-6d %-24s %d kr.%n",
                    member.getMemberNumber(), member.getName(), member.calculateFee(today));
        }
    }

    // ---------- Coach ----------

    private void coachMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Træner ---");
            System.out.println("1. Vis juniorhold og seniorhold");
            System.out.println("2. Registrer træningstid");
            System.out.println("3. Registrer stævneresultat");
            System.out.println("4. Vis en svømmers resultater");
            System.out.println("5. Vis top 5 i en disciplin");
            System.out.println("0. Tilbage");
            switch (readInt("Vælg: ")) {
                case 1 -> showTeams();
                case 2 -> registerTrainingTime();
                case 3 -> registerCompetitionResult();
                case 4 -> showSwimmerResults();
                case 5 -> showTopFive();
                case 0 -> back = true;
                default -> System.out.println("Ukendt valg.");
            }
        }
    }

    private void showTeams() {
        LocalDate today = LocalDate.now();
        printTeam("Juniorholdet", club.getTeam(true, today));
        printTeam("Seniorholdet", club.getTeam(false, today));
    }

    private void printTeam(String title, List<CompetitiveSwimmer> team) {
        System.out.println();
        System.out.println(title + ":");
        if (team.isEmpty()) {
            System.out.println("  Ingen svømmere.");
            return;
        }
        for (CompetitiveSwimmer swimmer : team) {
            System.out.println("  " + swimmer.getMemberNumber() + " " + swimmer.getName()
                    + " - " + disciplineNames(swimmer.getDisciplines()));
        }
    }

    private void registerTrainingTime() {
        Optional<CompetitiveSwimmer> swimmer = readSwimmer();
        if (swimmer.isEmpty()) {
            return;
        }
        Discipline discipline = readSwimmerDiscipline(swimmer.get());
        int time = readTime("Tid (fx 1:05.32): ");
        LocalDate date = readDate("Dato (dd-mm-åååå): ");
        try {
            boolean newBest = swimmer.get().registerTrainingTime(discipline, time, date);
            save();
            if (newBest) {
                System.out.println("Ny bedste tid i " + discipline.getDisplayName() + ": " + SwimTime.format(time));
            } else {
                System.out.println("Tiden er ikke bedre end den nuværende bedste tid. Den gamle tid beholdes.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Fejl: " + e.getMessage());
        }
    }

    private void registerCompetitionResult() {
        Optional<CompetitiveSwimmer> swimmer = readSwimmer();
        if (swimmer.isEmpty()) {
            return;
        }
        String competition = readText("Stævnets navn: ");
        LocalDate date = readDate("Dato (dd-mm-åååå): ");
        Discipline discipline = readSwimmerDiscipline(swimmer.get());
        int placement = readInt("Placering: ");
        if (placement < 1) {
            System.out.println("Fejl: Placeringen skal være 1 eller højere.");
            return;
        }
        int time = readTime("Tid (fx 1:05.32): ");
        try {
            swimmer.get().addCompetitionResult(new CompetitionResult(competition, date, discipline, placement, time));
            save();
            System.out.println("Stævneresultat registreret.");
        } catch (IllegalArgumentException e) {
            System.out.println("Fejl: " + e.getMessage());
        }
    }

    private void showSwimmerResults() {
        Optional<CompetitiveSwimmer> swimmer = readSwimmer();
        if (swimmer.isEmpty()) {
            return;
        }
        System.out.println();
        System.out.println("Resultater for " + swimmer.get().getName() + ":");
        System.out.println("Bedste træningstider:");
        boolean any = false;
        for (Discipline discipline : swimmer.get().getDisciplines()) {
            Optional<TrainingResult> best = swimmer.get().getBestTraining(discipline);
            if (best.isPresent()) {
                any = true;
                System.out.println("  " + discipline.getDisplayName() + ": " + SwimTime.format(best.get().getTimeHundredths())
                        + " (" + best.get().getDate().format(DATE_FORMAT) + ")");
            }
        }
        if (!any) {
            System.out.println("  Ingen registrerede træningstider.");
        }
        System.out.println("Stævneresultater:");
        List<CompetitionResult> results = swimmer.get().getCompetitionResults();
        if (results.isEmpty()) {
            System.out.println("  Ingen stævneresultater.");
        }
        for (CompetitionResult result : results) {
            System.out.println("  " + result.getCompetition() + " (" + result.getDate().format(DATE_FORMAT) + "), "
                    + result.getDiscipline().getDisplayName() + ": " + result.getPlacement() + ". plads, "
                    + SwimTime.format(result.getTimeHundredths()));
        }
    }

    private void showTopFive() {
        Discipline[] all = Discipline.values();
        System.out.println("Vælg disciplin:");
        for (int i = 0; i < all.length; i++) {
            System.out.println((i + 1) + ". " + all[i].getDisplayName());
        }
        int choice = readInt("Vælg: ");
        if (choice < 1 || choice > all.length) {
            System.out.println("Ukendt valg.");
            return;
        }
        Discipline discipline = all[choice - 1];
        LocalDate today = LocalDate.now();
        printRanking("Top 5 juniorer i " + discipline.getDisplayName(), club.getTopFive(discipline, true, today));
        printRanking("Top 5 seniorer i " + discipline.getDisplayName(), club.getTopFive(discipline, false, today));
    }

    private void printRanking(String title, List<RankingEntry> ranking) {
        System.out.println();
        System.out.println(title + ":");
        if (ranking.isEmpty()) {
            System.out.println("  Ingen svømmere med registreret tid.");
            return;
        }
        int place = 1;
        for (RankingEntry entry : ranking) {
            System.out.println("  " + place + ". " + entry.swimmer().getName() + " - "
                    + SwimTime.format(entry.result().getTimeHundredths())
                    + " (" + entry.result().getDate().format(DATE_FORMAT) + ")");
            place++;
        }
    }

    // ---------- Input helpers ----------

    private Optional<CompetitiveSwimmer> readSwimmer() {
        int number = readInt("Medlemsnummer: ");
        Optional<CompetitiveSwimmer> swimmer = club.findCompetitiveSwimmer(number);
        if (swimmer.isEmpty()) {
            System.out.println("Der findes ingen konkurrencesvømmer med medlemsnummer " + number + ".");
        }
        return swimmer;
    }

    private Discipline readSwimmerDiscipline(CompetitiveSwimmer swimmer) {
        List<Discipline> options = List.copyOf(swimmer.getDisciplines());
        while (true) {
            System.out.println("Vælg disciplin:");
            for (int i = 0; i < options.size(); i++) {
                System.out.println((i + 1) + ". " + options.get(i).getDisplayName());
            }
            int choice = readInt("Vælg: ");
            if (choice >= 1 && choice <= options.size()) {
                return options.get(choice - 1);
            }
            System.out.println("Ukendt valg.");
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Feltet må ikke være tomt.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Skriv et helt tal.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(scanner.nextLine().trim(), DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Ugyldig dato. Skriv fx 05-03-2005.");
            }
        }
    }

    private int readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return SwimTime.parse(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private String disciplineNames(Set<Discipline> disciplines) {
        StringBuilder builder = new StringBuilder();
        for (Discipline discipline : disciplines) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(discipline.getDisplayName());
        }
        return builder.toString();
    }

    private void save() {
        try {
            fileHandler.save(club);
        } catch (IOException e) {
            System.out.println("Advarsel: Data kunne ikke gemmes (" + e.getMessage() + ").");
        }
    }
}
