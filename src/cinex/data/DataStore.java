package cinex.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import cinex.model.Booking;
import cinex.model.Screening;
import cinex.model.Transaction;
import cinex.model.User;

/** In-memory state shared by one console session. */
public final class DataStore {
    private static final DataStore INSTANCE = new DataStore();

    private final Map<String, User> usersByEmail = new HashMap<>();
    private final Map<String, User> usersByPhone = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final Set<String> activeSessions = new HashSet<>();

    private DataStore() {
        addUser(new User("Admin", "admin@cinex.com", "9999999999", "admin123"));
        addUser(new User("John", "john@cinex.com", "9876543210", "john123"));
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public boolean addUser(User user) {
        String key = emailKey(user.getEmail());
        if (usersByEmail.containsKey(key) || usersByPhone.containsKey(user.getPhone()))
            return false;
        usersByEmail.put(key, user);
        usersByPhone.put(user.getPhone(), user);
        return true;
    }

    public User getUserByEmail(String email) {
        return usersByEmail.get(emailKey(email));
    }

    public User getUserByPhone(String phone) {
        return usersByPhone.get(phone);
    }

    private static String emailKey(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public void addActiveSession(String userId) {
        activeSessions.add(userId);
    }

    public void removeActiveSession(String userId) {
        activeSessions.remove(userId);
    }

    public synchronized List<Booking> getUserBookings(String userId) {
        return bookings.stream().filter(booking -> booking.getUserId().equals(userId)).toList();
    }

    public synchronized List<String> getBookedSeats(Screening screening) {
        return bookings.stream().filter(booking -> booking.getScreening().equals(screening))
                .flatMap(booking -> booking.getSeats().stream()).toList();
    }

    public synchronized int confirmBooking(User user, Booking booking, int pointsToRedeem) {
        List<String> seats = booking.getSeats();
        List<String> booked = getBookedSeats(booking.getScreening());
        if (seats.isEmpty() || Set.copyOf(seats).size() != seats.size()
                || seats.stream().anyMatch(booked::contains)) {
            throw new IllegalStateException("Booking must contain distinct, available seats");
        }
        double amount = booking.getTotalAmount();
        int earned = (int) (amount / 100);
        user.redeemLoyaltyPoints(pointsToRedeem);
        user.addLoyaltyPoints(earned);
        user.addSpending(amount);
        bookings.add(booking);
        transactions.add(new Transaction(user.getUserId(), "MULTIPLEX", amount, "Payment for MULTIPLEX"));
        return earned;
    }
}
