package data;

import domain.ActivityType;
import domain.Club;
import domain.CompetitionResult;
import domain.CompetitiveSwimmer;
import domain.Discipline;
import domain.Member;
import domain.Membership;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class FileHandler {
    private static final String SEPARATOR = ";";
    private static final String DISCIPLINE_SEPARATOR = "\\|";

    private final Path membersFile;
    private final Path trainingFile;
    private final Path competitionFile;

    public FileHandler(Path directory) {
        this.membersFile = directory.resolve("members.csv");
        this.trainingFile = directory.resolve("training_results.csv");
        this.competitionFile = directory.resolve("competition_results.csv");
    }

    public List<String> load(Club club) {
        List<String> warnings = new ArrayList<>();
        loadMembers(club, warnings);
        loadTrainingResults(club, warnings);
        loadCompetitionResults(club, warnings);
        return warnings;
    }

    public void save(Club club) throws IOException {
        List<String> memberLines = new ArrayList<>();
        List<String> trainingLines = new ArrayList<>();
        List<String> competitionLines = new ArrayList<>();
        memberLines.add("memberNumber;name;birthDate;membership;activityType;paid;disciplines");
        trainingLines.add("memberNumber;discipline;bestTimeHundredths;date");
        competitionLines.add("memberNumber;competition;date;discipline;placement;timeHundredths");

        for (Member member : club.getMembers()) {
            memberLines.add(String.join(SEPARATOR,
                    String.valueOf(member.getMemberNumber()),
                    member.getName(),
                    member.getBirthDate().toString(),
                    member.getMembership().name(),
                    member.getActivityType().name(),
                    String.valueOf(member.hasPaid()),
                    disciplinesToText(member)));
            if (member instanceof CompetitiveSwimmer swimmer) {
                swimmer.getTrainingResults().forEach(result -> trainingLines.add(String.join(SEPARATOR,
                        String.valueOf(member.getMemberNumber()),
                        result.getDiscipline().name(),
                        String.valueOf(result.getTimeHundredths()),
                        result.getDate().toString())));
                swimmer.getCompetitionResults().forEach(result -> competitionLines.add(String.join(SEPARATOR,
                        String.valueOf(member.getMemberNumber()),
                        result.getCompetition(),
                        result.getDate().toString(),
                        result.getDiscipline().name(),
                        String.valueOf(result.getPlacement()),
                        String.valueOf(result.getTimeHundredths()))));
            }
        }
        Files.write(membersFile, memberLines, StandardCharsets.UTF_8);
        Files.write(trainingFile, trainingLines, StandardCharsets.UTF_8);
        Files.write(competitionFile, competitionLines, StandardCharsets.UTF_8);
    }

    private String disciplinesToText(Member member) {
        if (!(member instanceof CompetitiveSwimmer swimmer)) {
            return "";
        }
        List<String> names = new ArrayList<>();
        for (Discipline discipline : swimmer.getDisciplines()) {
            names.add(discipline.name());
        }
        return String.join("|", names);
    }

    private void loadMembers(Club club, List<String> warnings) {
        for (String[] fields : readRows(membersFile, warnings)) {
            try {
                int number = Integer.parseInt(fields[0].trim());
                String name = fields[1].trim();
                LocalDate birthDate = LocalDate.parse(fields[2].trim());
                Membership membership = Membership.valueOf(fields[3].trim());
                ActivityType type = ActivityType.valueOf(fields[4].trim());
                boolean paid = Boolean.parseBoolean(fields[5].trim());
                Member member;
                if (type == ActivityType.COMPETITIVE) {
                    member = new CompetitiveSwimmer(number, name, birthDate, paid,
                            parseDisciplines(fields.length > 6 ? fields[6] : ""));
                } else {
                    member = new Member(number, name, birthDate, membership, type, paid);
                }
                club.addMember(member);
            } catch (RuntimeException e) {
                warnings.add("Medlemslinje sprunget over: " + String.join(SEPARATOR, fields));
            }
        }
    }

    private void loadTrainingResults(Club club, List<String> warnings) {
        for (String[] fields : readRows(trainingFile, warnings)) {
            try {
                CompetitiveSwimmer swimmer = club.findCompetitiveSwimmer(Integer.parseInt(fields[0].trim())).orElseThrow();
                swimmer.registerTrainingTime(Discipline.valueOf(fields[1].trim()),
                        Integer.parseInt(fields[2].trim()), LocalDate.parse(fields[3].trim()));
            } catch (RuntimeException e) {
                warnings.add("Træningsresultat sprunget over: " + String.join(SEPARATOR, fields));
            }
        }
    }

    private void loadCompetitionResults(Club club, List<String> warnings) {
        for (String[] fields : readRows(competitionFile, warnings)) {
            try {
                CompetitiveSwimmer swimmer = club.findCompetitiveSwimmer(Integer.parseInt(fields[0].trim())).orElseThrow();
                swimmer.addCompetitionResult(new CompetitionResult(fields[1].trim(),
                        LocalDate.parse(fields[2].trim()), Discipline.valueOf(fields[3].trim()),
                        Integer.parseInt(fields[4].trim()), Integer.parseInt(fields[5].trim())));
            } catch (RuntimeException e) {
                warnings.add("Stævneresultat sprunget over: " + String.join(SEPARATOR, fields));
            }
        }
    }

    private Set<Discipline> parseDisciplines(String text) {
        Set<Discipline> disciplines = EnumSet.noneOf(Discipline.class);
        for (String part : text.trim().split(DISCIPLINE_SEPARATOR)) {
            if (!part.isBlank()) {
                disciplines.add(Discipline.valueOf(part.trim()));
            }
        }
        return disciplines;
    }

    private List<String[]> readRows(Path file, List<String> warnings) {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) {
            return rows;
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                if (!lines.get(i).isBlank()) {
                    rows.add(lines.get(i).split(SEPARATOR, -1));
                }
            }
        } catch (IOException e) {
            warnings.add("Kunne ikke læse filen " + file.getFileName() + ".");
        }
        return rows;
    }
}
