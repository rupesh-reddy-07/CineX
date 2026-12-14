package cinex.model;

import java.time.LocalDateTime;

/** Identifies one occurrence of a movie in the demo schedule. */
public record Screening(String cinema, int screenNumber, String movieTitle, LocalDateTime startsAt) {
}
