package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CompetitiveSwimmer extends Member {
    private final Set<Discipline> disciplines;
    private final List<TrainingResult> trainingResults = new ArrayList<>();
    private final List<CompetitionResult> competitionResults = new ArrayList<>();

    public CompetitiveSwimmer(int memberNumber, String name, LocalDate birthDate,
                              boolean paid, Set<Discipline> disciplines) {
        super(memberNumber, name, birthDate, Membership.ACTIVE, ActivityType.COMPETITIVE, paid);
        if (disciplines == null || disciplines.isEmpty()) {
            throw new IllegalArgumentException("En konkurrencesvømmer skal have mindst én disciplin.");
        }
        this.disciplines = EnumSet.copyOf(disciplines);
    }

    public Set<Discipline> getDisciplines() {
        return EnumSet.copyOf(disciplines);
    }

    public boolean isActiveIn(Discipline discipline) {
        return disciplines.contains(discipline);
    }

    public List<TrainingResult> getTrainingResults() {
        return new ArrayList<>(trainingResults);
    }

    public List<CompetitionResult> getCompetitionResults() {
        return new ArrayList<>(competitionResults);
    }

    public Optional<TrainingResult> getBestTraining(Discipline discipline) {
        for (TrainingResult result : trainingResults) {
            if (result.getDiscipline() == discipline) {
                return Optional.of(result);
            }
        }
        return Optional.empty();
    }

    /**
     * Registers a training time. Returns true if it became the new best time,
     * false if the old best time was kept.
     */
    public boolean registerTrainingTime(Discipline discipline, int timeHundredths, LocalDate date) {
        requireDiscipline(discipline);
        Optional<TrainingResult> current = getBestTraining(discipline);
        if (current.isPresent() && timeHundredths >= current.get().getTimeHundredths()) {
            return false;
        }
        current.ifPresent(trainingResults::remove);
        trainingResults.add(new TrainingResult(discipline, timeHundredths, date));
        return true;
    }

    public void addCompetitionResult(CompetitionResult result) {
        requireDiscipline(result.getDiscipline());
        competitionResults.add(result);
    }

    private void requireDiscipline(Discipline discipline) {
        if (!isActiveIn(discipline)) {
            throw new IllegalArgumentException("Svømmeren er ikke aktiv i " + discipline.getDisplayName() + ".");
        }
    }
}
