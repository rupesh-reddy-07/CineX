package cinex.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import cinex.service.TimeService;

public final class Booking {
    private final String bookingId = "BK" + UUID.randomUUID();
    private final String userId;
    private final Screening screening;
    private final List<String> seats;
    private final double totalAmount;
    private final int movieDuration;

    public Booking(String userId, Screening screening, List<String> seats, double totalAmount,
            int movieDuration) {
        this.userId = userId;
        this.screening = screening;
        this.seats = List.copyOf(seats);
        this.totalAmount = totalAmount;
        this.movieDuration = movieDuration;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public Screening getScreening() {
        return screening;
    }

    public String getMultiplexName() {
        return screening.cinema();
    }

    public int getScreenNumber() {
        return screening.screenNumber();
    }

    public String getMovieTitle() {
        return screening.movieTitle();
    }

    public List<String> getSeats() {
        return seats;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(screening.startsAt()))
            return "UPCOMING";
        if (now.isBefore(screening.startsAt().plusMinutes(movieDuration)))
            return "LIVE";
        return "COMPLETED";
    }

    public String getTimeUntilMovie() {
        return TimeService.getTimeUntil(screening.startsAt());
    }
}
