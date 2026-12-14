package cinex;

import java.time.LocalDateTime;
import java.util.List;

import cinex.data.DataStore;
import cinex.model.Booking;
import cinex.model.Screening;
import cinex.multiplex.SeatLayout;
import cinex.multiplex.ShowTime;
import cinex.service.BillingEngine;
import cinex.service.ValidationService;

public final class CineXChecks {
    private CineXChecks() {
    }

    public static void main(String[] args) {
        check(ValidationService.isValidEmail("demo.user+test@example.com"), "valid email");
        check(!ValidationService.isValidEmail("name@@example.com"), "invalid email");
        check(ValidationService.isValidIndianPhone("8765432109"), "valid phone");
        check(!ValidationService.isValidIndianPhone("876543210a"), "invalid phone");

        var bill = BillingEngine.calculate(200 + 199 * 0.90);
        check(bill.getGst() == 18.96 && bill.getFinalAmount() == 398.06, "snack discount and GST");
        check(BillingEngine.calculate(0).getFinalAmount() == 0, "zero subtotal");

        var slot = new ShowTime("12:00 PM", "Matinee");
        var starts = LocalDateTime.of(2030, 1, 2, 12, 0);
        check(slot.startTime().getHour() == 12, "parse noon");
        check(!slot.canBookAt(starts, starts.minusMinutes(30)), "exact cutoff");
        check(slot.canBookAt(starts, starts.minusMinutes(30).minusSeconds(1)), "before cutoff");

        var store = DataStore.getInstance();
        var user = store.getUserByEmail(" JOHN@cinex.com ");
        check(user != null && user.matchesPassword("john123"), "demo login and normalized email");
        var screening = new Screening("PVR Cinemas", 1, "JAWAN", starts);
        var tomorrow = new Screening("PVR Cinemas", 1, "JAWAN", starts.plusDays(1));
        var otherMovie = new Screening("PVR Cinemas", 1, "SALAAR", starts);
        var layout = new SeatLayout(10, 13, List.of("A1"));
        layout.toggleSelect(0, 0);
        layout.toggleSelect(0, 1);
        check(layout.getSelectedSeats().equals(List.of("A2")) && layout.getTotalPrice() == 200,
                "booked seat and tier pricing");
        var booking = new Booking(user.getUserId(), screening, layout.getSelectedSeats(), 210, 169);
        check(store.confirmBooking(user, booking, 0) == 2, "earned points");
        check(store.getBookedSeats(screening).equals(List.of("A2")), "saved reservation");
        check(store.getBookedSeats(tomorrow).isEmpty() && store.getBookedSeats(otherMovie).isEmpty(),
                "independent screening inventories");
        try {
            store.confirmBooking(user, booking, 0);
            throw new AssertionError("duplicate reservation accepted");
        } catch (IllegalStateException expected) {
            check(user.getTotalSpent() == 210 && user.getLoyaltyPoints() == 2
                    && store.getUserBookings(user.getUserId()).size() == 1, "duplicate leaves state intact");
        }
        System.out.println("CineX checks passed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition)
            throw new AssertionError(description);
    }
}
