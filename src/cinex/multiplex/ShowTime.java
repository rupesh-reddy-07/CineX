package cinex.multiplex;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** A schedule slot that repeats on each date in the demo. */
public final class ShowTime {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a",
            Locale.ENGLISH);
    private static final int BOOKING_CUTOFF_MINUTES = 30;

    private final LocalTime startTime;
    private final String label;

    public ShowTime(String time, String label) {
        this.startTime = LocalTime.parse(time, TIME_FORMAT);
        this.label = label;
    }

    public LocalTime startTime() {
        return startTime;
    }

    public String getTime() {
        return startTime.format(TIME_FORMAT);
    }

    public String getLabel() {
        return label;
    }

    public boolean canBookAt(LocalDateTime startsAt, LocalDateTime now) {
        return startsAt.isAfter(now.plusMinutes(BOOKING_CUTOFF_MINUTES));
    }

    public String getAvailabilityBar(int free, int capacity) {
        int filled = free * 20 / capacity;
        String status = free == 0 ? "FULL"
                : free * 2 >= capacity ? "AVAILABLE"
                        : free * 10 >= capacity ? "FILLING FAST!" : "ALMOST FULL!";
        return "[" + "=".repeat(filled) + " ".repeat(20 - filled) + "] " + free + "/" + capacity + " "
                + status;
    }
}
