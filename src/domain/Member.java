package domain;

import java.time.LocalDate;
import java.time.Period;

public class Member {
    public static final int JUNIOR_FEE = 1000;
    public static final int SENIOR_FEE = 1600;
    public static final int PASSIVE_FEE = 500;
    public static final double SENIOR_DISCOUNT = 0.25;
    public static final int SENIOR_AGE = 18;
    public static final int DISCOUNT_AGE = 60;

    private final int memberNumber;
    private final String name;
    private final LocalDate birthDate;
    private final Membership membership;
    private final ActivityType activityType;
    private boolean paid;

    public Member(int memberNumber, String name, LocalDate birthDate,
                  Membership membership, ActivityType activityType, boolean paid) {
        this.memberNumber = memberNumber;
        this.name = name;
        this.birthDate = birthDate;
        this.membership = membership;
        this.activityType = activityType;
        this.paid = paid;
    }

    public int getMemberNumber() {
        return memberNumber;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public Membership getMembership() {
        return membership;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public boolean hasPaid() {
        return paid;
    }

    public void registerPayment() {
        paid = true;
    }

    public int getAge(LocalDate date) {
        return Period.between(birthDate, date).getYears();
    }

    public boolean isJunior(LocalDate date) {
        return getAge(date) < SENIOR_AGE;
    }

    public int calculateFee(LocalDate date) {
        if (membership == Membership.PASSIVE) {
            return PASSIVE_FEE;
        }
        int age = getAge(date);
        if (age < SENIOR_AGE) {
            return JUNIOR_FEE;
        }
        if (age >= DISCOUNT_AGE) {
            return (int) Math.round(SENIOR_FEE * (1 - SENIOR_DISCOUNT));
        }
        return SENIOR_FEE;
    }
}
