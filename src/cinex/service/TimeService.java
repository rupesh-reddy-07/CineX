package cinex.service;

import java.time.Duration;
import java.time.LocalDateTime;

public class TimeService {

    public static String getTimeUntil(LocalDateTime movieTime) {
        Duration diff = Duration.between(LocalDateTime.now(), movieTime);
        if (diff.isNegative())
            return "STARTED";
        long hours = diff.toHours();
        long mins = diff.toMinutes() % 60;
        if (hours > 0)
            return hours + "h " + mins + "m";
        if (mins > 5)
            return mins + " mins";
        if (mins > 0)
            return mins + " min - HURRY!";
        return "NOW!";
    }

    public static boolean hasStarted(LocalDateTime movieTime) {
        return !LocalDateTime.now().isBefore(movieTime);
    }

    public static boolean isWithin15Mins(LocalDateTime movieTime) {
        Duration diff = Duration.between(LocalDateTime.now(), movieTime);
        return !diff.isNegative() && diff.compareTo(Duration.ofMinutes(15)) <= 0;
    }
}
