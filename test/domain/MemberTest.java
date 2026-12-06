package domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private Member activeMember(String birthDate) {
        return new Member(1, "Test", LocalDate.parse(birthDate), Membership.ACTIVE, ActivityType.EXERCISER, false);
    }

    private Member passiveMember(String birthDate) {
        return new Member(1, "Test", LocalDate.parse(birthDate), Membership.PASSIVE, ActivityType.NONE, false);
    }

    @Test
    void activeJuniorPays1000() {
        assertEquals(1000, activeMember("2008-12-02").calculateFee(TODAY)); // 17 years
    }

    @Test
    void activeSeniorPays1600OnEighteenthBirthday() {
        assertEquals(1600, activeMember("2008-12-01").calculateFee(TODAY)); // turns 18 today
    }

    @Test
    void activeSeniorPays1600DayBeforeSixtieth() {
        assertEquals(1600, activeMember("1966-12-02").calculateFee(TODAY)); // 59 years
    }

    @Test
    void activeSeniorGetsDiscountOnSixtiethBirthday() {
        assertEquals(1200, activeMember("1966-12-01").calculateFee(TODAY)); // turns 60 today
    }

    @Test
    void oldSeniorPays1200() {
        assertEquals(1200, activeMember("1950-05-10").calculateFee(TODAY));
    }

    @Test
    void passiveMemberPays500RegardlessOfAge() {
        assertEquals(500, passiveMember("2016-01-01").calculateFee(TODAY));
        assertEquals(500, passiveMember("1956-01-01").calculateFee(TODAY));
    }

    @Test
    void ageIsCalculatedInWholeYears() {
        assertEquals(17, activeMember("2008-12-02").getAge(TODAY));
        assertEquals(18, activeMember("2008-12-01").getAge(TODAY));
    }

    @Test
    void juniorIsUnderEighteen() {
        assertTrue(activeMember("2008-12-02").isJunior(TODAY));
        assertFalse(activeMember("2008-12-01").isJunior(TODAY));
    }

    @Test
    void newMemberHasNotPaidUntilPaymentIsRegistered() {
        Member member = activeMember("1990-01-01");
        assertFalse(member.hasPaid());
        member.registerPayment();
        assertTrue(member.hasPaid());
    }
}
