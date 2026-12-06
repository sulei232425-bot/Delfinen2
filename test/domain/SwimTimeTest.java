package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SwimTimeTest {

    @Test
    void parsesMinutesSecondsAndHundredths() {
        assertEquals(6532, SwimTime.parse("1:05.32"));
    }

    @Test
    void parsesTimeWithoutMinutes() {
        assertEquals(5840, SwimTime.parse("58.40"));
    }

    @Test
    void formatsTimeWithAndWithoutMinutes() {
        assertEquals("1:05.32", SwimTime.format(6532));
        assertEquals("58.40", SwimTime.format(5840));
    }

    @Test
    void invalidTimesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> SwimTime.parse("abc"));
        assertThrows(IllegalArgumentException.class, () -> SwimTime.parse("1:75.00"));
        assertThrows(IllegalArgumentException.class, () -> SwimTime.parse("0.00"));
        assertThrows(IllegalArgumentException.class, () -> SwimTime.parse(""));
    }
}
