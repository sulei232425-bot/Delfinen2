package domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Helper for swim times. A time is stored as a whole number of hundredths of a second,
 * so 1:05.32 is stored as 6532.
 */
public final class SwimTime {

    private static final Pattern TIME_PATTERN = Pattern.compile("^(?:(\\d{1,2}):)?(\\d{1,2})[.,](\\d{2})$");

    private SwimTime() {
    }

    public static int parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Tiden mangler.");
        }
        Matcher matcher = TIME_PATTERN.matcher(text.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Ugyldig tid. Skriv fx 1:05.32 eller 58.40.");
        }
        int minutes = matcher.group(1) == null ? 0 : Integer.parseInt(matcher.group(1));
        int seconds = Integer.parseInt(matcher.group(2));
        int hundredths = Integer.parseInt(matcher.group(3));
        if (matcher.group(1) != null && seconds >= 60) {
            throw new IllegalArgumentException("Sekunder skal være under 60, når der er minutter.");
        }
        int total = (minutes * 60 + seconds) * 100 + hundredths;
        if (total <= 0) {
            throw new IllegalArgumentException("Tiden skal være større end 0.");
        }
        return total;
    }

    public static String format(int hundredths) {
        int minutes = hundredths / 6000;
        int seconds = (hundredths / 100) % 60;
        int rest = hundredths % 100;
        if (minutes > 0) {
            return String.format("%d:%02d.%02d", minutes, seconds, rest);
        }
        return String.format("%d.%02d", seconds, rest);
    }
}
