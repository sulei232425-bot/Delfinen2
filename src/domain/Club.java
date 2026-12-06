package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Club {
    private static final int TOP_LIST_SIZE = 5;

    private final List<Member> members = new ArrayList<>();

    public List<Member> getMembers() {
        return new ArrayList<>(members);
    }

    public int getNextMemberNumber() {
        int highest = 0;
        for (Member member : members) {
            highest = Math.max(highest, member.getMemberNumber());
        }
        return highest + 1;
    }

    public void addMember(Member member) {
        if (findMember(member.getMemberNumber()).isPresent()) {
            throw new IllegalArgumentException("Medlemsnummer " + member.getMemberNumber() + " findes allerede.");
        }
        members.add(member);
    }

    public Member createMember(String name, LocalDate birthDate, Membership membership,
                               ActivityType activityType, Set<Discipline> disciplines, LocalDate today) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Navnet må ikke være tomt.");
        }
        if (birthDate == null || birthDate.isAfter(today)) {
            throw new IllegalArgumentException("Fødselsdatoen skal være en dato i fortiden.");
        }
        int number = getNextMemberNumber();
        Member member;
        if (membership == Membership.PASSIVE) {
            member = new Member(number, name.trim(), birthDate, Membership.PASSIVE, ActivityType.NONE, false);
        } else if (activityType == ActivityType.COMPETITIVE) {
            member = new CompetitiveSwimmer(number, name.trim(), birthDate, false, disciplines);
        } else {
            member = new Member(number, name.trim(), birthDate, Membership.ACTIVE, ActivityType.EXERCISER, false);
        }
        members.add(member);
        return member;
    }

    public Optional<Member> findMember(int memberNumber) {
        for (Member member : members) {
            if (member.getMemberNumber() == memberNumber) {
                return Optional.of(member);
            }
        }
        return Optional.empty();
    }

    public Optional<CompetitiveSwimmer> findCompetitiveSwimmer(int memberNumber) {
        Optional<Member> member = findMember(memberNumber);
        if (member.isPresent() && member.get() instanceof CompetitiveSwimmer swimmer) {
            return Optional.of(swimmer);
        }
        return Optional.empty();
    }

    public int calculateExpectedFees(LocalDate date) {
        int total = 0;
        for (Member member : members) {
            total += member.calculateFee(date);
        }
        return total;
    }

    public List<Member> getMembersInArrears() {
        List<Member> result = new ArrayList<>();
        for (Member member : members) {
            if (!member.hasPaid()) {
                result.add(member);
            }
        }
        return result;
    }

    public List<CompetitiveSwimmer> getTeam(boolean junior, LocalDate date) {
        List<CompetitiveSwimmer> team = new ArrayList<>();
        for (Member member : members) {
            if (member instanceof CompetitiveSwimmer swimmer && swimmer.isJunior(date) == junior) {
                team.add(swimmer);
            }
        }
        return team;
    }

    public List<RankingEntry> getTopFive(Discipline discipline, boolean junior, LocalDate date) {
        List<RankingEntry> entries = new ArrayList<>();
        for (CompetitiveSwimmer swimmer : getTeam(junior, date)) {
            if (swimmer.isActiveIn(discipline)) {
                swimmer.getBestTraining(discipline)
                        .ifPresent(result -> entries.add(new RankingEntry(swimmer, result)));
            }
        }
        entries.sort(Comparator.comparingInt(entry -> entry.result().getTimeHundredths()));
        return entries.size() > TOP_LIST_SIZE ? new ArrayList<>(entries.subList(0, TOP_LIST_SIZE)) : entries;
    }
}
