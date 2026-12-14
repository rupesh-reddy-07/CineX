package cinex.service;

import java.time.Duration;
import java.time.LocalDateTime;

public class CountdownService {

    public static String getCountdownString(LocalDateTime movieTime) {
        Duration diff = Duration.between(LocalDateTime.now(), movieTime);
        if (diff.isNegative())
            return "STARTED";
        long h = diff.toHours(), m = diff.toMinutes() % 60, s = diff.getSeconds() % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
