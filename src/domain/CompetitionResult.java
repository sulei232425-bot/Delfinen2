package domain;

import java.time.LocalDate;

public class CompetitionResult {
    private final String competition;
    private final LocalDate date;
    private final Discipline discipline;
    private final int placement;
    private final int timeHundredths;

    public CompetitionResult(String competition, LocalDate date, Discipline discipline,
                             int placement, int timeHundredths) {
        this.competition = competition;
        this.date = date;
        this.discipline = discipline;
        this.placement = placement;
        this.timeHundredths = timeHundredths;
    }

    public String getCompetition() {
        return competition;
    }

    public LocalDate getDate() {
        return date;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public int getPlacement() {
        return placement;
    }

    public int getTimeHundredths() {
        return timeHundredths;
    }
}
