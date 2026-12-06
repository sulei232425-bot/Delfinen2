package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClubTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
    private static final LocalDate TRAINING_DATE = LocalDate.of(2026, 11, 10);

    private Club club;

    @BeforeEach
    void setUp() {
        club = new Club();
    }

    private CompetitiveSwimmer addSwimmer(String name, String birthDate, Discipline... disciplines) {
        Set<Discipline> set = EnumSet.copyOf(List.of(disciplines));
        return (CompetitiveSwimmer) club.createMember(name, LocalDate.parse(birthDate), Membership.ACTIVE,
                ActivityType.COMPETITIVE, set, TODAY);
    }

    @Test
    void membersGetUniqueNumbers() {
        Member first = club.createMember("A", LocalDate.of(1990, 1, 1), Membership.ACTIVE,
                ActivityType.EXERCISER, Set.of(), TODAY);
        Member second = club.createMember("B", LocalDate.of(1991, 1, 1), Membership.PASSIVE,
                ActivityType.NONE, Set.of(), TODAY);
        assertEquals(1, first.getMemberNumber());
        assertEquals(2, second.getMemberNumber());
    }

    @Test
    void competitiveSwimmerWithoutDisciplineIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                club.createMember("A", LocalDate.of(1990, 1, 1), Membership.ACTIVE,
                        ActivityType.COMPETITIVE, EnumSet.noneOf(Discipline.class), TODAY));
        assertTrue(club.getMembers().isEmpty());
    }

    @Test
    void futureBirthDateAndEmptyNameAreRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                club.createMember("A", TODAY.plusDays(1), Membership.ACTIVE, ActivityType.EXERCISER, Set.of(), TODAY));
        assertThrows(IllegalArgumentException.class, () ->
                club.createMember(" ", LocalDate.of(1990, 1, 1), Membership.ACTIVE, ActivityType.EXERCISER, Set.of(), TODAY));
    }

    @Test
    void expectedFeesIsSumOfAllMembers() {
        club.createMember("Junior", LocalDate.of(2008, 12, 2), Membership.ACTIVE, ActivityType.EXERCISER, Set.of(), TODAY);
        club.createMember("Senior", LocalDate.of(1990, 1, 1), Membership.ACTIVE, ActivityType.EXERCISER, Set.of(), TODAY);
        club.createMember("Passive", LocalDate.of(1990, 1, 1), Membership.PASSIVE, ActivityType.NONE, Set.of(), TODAY);
        assertEquals(3100, club.calculateExpectedFees(TODAY));
    }

    @Test
    void newMemberIsInArrearsUntilPaymentIsRegistered() {
        Member member = club.createMember("A", LocalDate.of(1990, 1, 1), Membership.ACTIVE,
                ActivityType.EXERCISER, Set.of(), TODAY);
        assertEquals(1, club.getMembersInArrears().size());
        member.registerPayment();
        assertTrue(club.getMembersInArrears().isEmpty());
    }

    @Test
    void arrearsListOnlyContainsMembersWhoHaveNotPaid() {
        Member first = club.createMember("A", LocalDate.of(1990, 1, 1), Membership.ACTIVE,
                ActivityType.EXERCISER, Set.of(), TODAY);
        club.createMember("B", LocalDate.of(1991, 1, 1), Membership.ACTIVE, ActivityType.EXERCISER, Set.of(), TODAY);
        first.registerPayment();
        List<Member> arrears = club.getMembersInArrears();
        assertEquals(1, arrears.size());
        assertEquals("B", arrears.get(0).getName());
    }

    @Test
    void betterTrainingTimeReplacesBestTime() {
        CompetitiveSwimmer swimmer = addSwimmer("A", "2000-01-01", Discipline.CRAWL);
        assertTrue(swimmer.registerTrainingTime(Discipline.CRAWL, 6532, TRAINING_DATE));
        assertTrue(swimmer.registerTrainingTime(Discipline.CRAWL, 6310, TRAINING_DATE));
        assertEquals(6310, swimmer.getBestTraining(Discipline.CRAWL).get().getTimeHundredths());
    }

    @Test
    void worseTrainingTimeKeepsOldBestTime() {
        CompetitiveSwimmer swimmer = addSwimmer("A", "2000-01-01", Discipline.CRAWL);
        swimmer.registerTrainingTime(Discipline.CRAWL, 6532, TRAINING_DATE);
        assertFalse(swimmer.registerTrainingTime(Discipline.CRAWL, 6700, TRAINING_DATE));
        assertEquals(6532, swimmer.getBestTraining(Discipline.CRAWL).get().getTimeHundredths());
    }

    @Test
    void timeInDisciplineSwimmerIsNotActiveInIsRejected() {
        CompetitiveSwimmer swimmer = addSwimmer("A", "2000-01-01", Discipline.CRAWL);
        assertThrows(IllegalArgumentException.class, () ->
                swimmer.registerTrainingTime(Discipline.BUTTERFLY, 6000, TRAINING_DATE));
        assertThrows(IllegalArgumentException.class, () ->
                swimmer.addCompetitionResult(new CompetitionResult("Cup", TRAINING_DATE, Discipline.BUTTERFLY, 1, 6000)));
    }

    @Test
    void topFiveShowsFiveFastestJuniorsWithFastestFirst() {
        int time = 6000;
        for (int i = 1; i <= 7; i++) {
            CompetitiveSwimmer swimmer = addSwimmer("Junior" + i, "2010-01-01", Discipline.CRAWL);
            swimmer.registerTrainingTime(Discipline.CRAWL, time + i * 100, TRAINING_DATE);
        }
        List<RankingEntry> top = club.getTopFive(Discipline.CRAWL, true, TODAY);
        assertEquals(5, top.size());
        assertEquals("Junior1", top.get(0).swimmer().getName());
        assertEquals("Junior5", top.get(4).swimmer().getName());
    }

    @Test
    void topFiveSeparatesJuniorsAndSeniors() {
        CompetitiveSwimmer junior = addSwimmer("Junior", "2010-01-01", Discipline.CRAWL);
        CompetitiveSwimmer senior = addSwimmer("Senior", "1990-01-01", Discipline.CRAWL);
        junior.registerTrainingTime(Discipline.CRAWL, 6000, TRAINING_DATE);
        senior.registerTrainingTime(Discipline.CRAWL, 5500, TRAINING_DATE);
        assertEquals("Junior", club.getTopFive(Discipline.CRAWL, true, TODAY).get(0).swimmer().getName());
        assertEquals("Senior", club.getTopFive(Discipline.CRAWL, false, TODAY).get(0).swimmer().getName());
    }

    @Test
    void topFiveShowsOnlySwimmersWithTimeAndEachOnlyOnce() {
        CompetitiveSwimmer withTimes = addSwimmer("WithTimes", "1990-01-01", Discipline.CRAWL);
        addSwimmer("WithoutTime", "1991-01-01", Discipline.CRAWL);
        withTimes.registerTrainingTime(Discipline.CRAWL, 6000, TRAINING_DATE);
        withTimes.registerTrainingTime(Discipline.CRAWL, 5900, TRAINING_DATE);
        List<RankingEntry> top = club.getTopFive(Discipline.CRAWL, false, TODAY);
        assertEquals(1, top.size());
        assertEquals(5900, top.get(0).result().getTimeHundredths());
    }

    @Test
    void teamsContainOnlyCompetitiveSwimmersSplitByAge() {
        addSwimmer("Junior", "2008-12-02", Discipline.CRAWL);
        addSwimmer("Senior", "2008-12-01", Discipline.CRAWL);
        club.createMember("Exerciser", LocalDate.of(1990, 1, 1), Membership.ACTIVE, ActivityType.EXERCISER, Set.of(), TODAY);
        assertEquals(1, club.getTeam(true, TODAY).size());
        assertEquals(1, club.getTeam(false, TODAY).size());
    }
}
