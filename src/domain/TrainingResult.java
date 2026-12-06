package domain;

import java.time.LocalDate;

public class TrainingResult {
    private final Discipline discipline;
    private final int timeHundredths;
    private final LocalDate date;

    public TrainingResult(Discipline discipline, int timeHundredths, LocalDate date) {
        this.discipline = discipline;
        this.timeHundredths = timeHundredths;
        this.date = date;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public int getTimeHundredths() {
        return timeHundredths;
    }

    public LocalDate getDate() {
        return date;
    }
}
