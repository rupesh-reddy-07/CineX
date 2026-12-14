package cinex;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import cinex.data.DataStore;
import cinex.model.Bill;
import cinex.model.Booking;
import cinex.model.Screening;
import cinex.model.User;
import cinex.multiplex.AMB;
import cinex.multiplex.CinemaFoodCounter;
import cinex.multiplex.Movie;
import cinex.multiplex.MovieMax;
import cinex.multiplex.Multiplex;
import cinex.multiplex.PVR;
import cinex.multiplex.Screen;
import cinex.multiplex.SeatLayout;
import cinex.multiplex.ShowTime;
import cinex.service.AuthService;
import cinex.service.BillingEngine;
import cinex.service.PaymentGateway;
import cinex.service.TimeService;
import cinex.ui.BrandColors;
import cinex.ui.EmojiConstants;
import cinex.ui.UIHelper;

public final class Main {

    private final DataStore store = DataStore.getInstance();
    private final Multiplex[] cinemas = { new PVR(), new AMB(), new MovieMax() };
    private final Movie[] allMovies = Movie.getAllMovies();
    private User currentUser;

    public static void main(String[] args) {
        try {
            new Main().run();
        } catch (UIHelper.EndOfInput end) {
            System.out.println("\nInput closed. Goodbye!");
        } finally {
            UIHelper.showCursor();
        }
    }

    private void run() {
        showSplashScreen();
        while ((currentUser = AuthService.showAuthMenu()) != null) {
            try {
                while (currentUser != null) {
                    switch (showMainMenu()) {
                    case 1 -> handleMovieSelection();
                    case 2 -> showMyBookings();
                    case 3 -> showProfile();
                    case 4 -> logout();
                    default -> throw new IllegalStateException("Unexpected menu option");
                    }
                }
            } finally {
                endSession();
            }
        }
    }

    // ==================== SPLASH ====================

    private static void showSplashScreen() {
        UIHelper.clearScreen();
        if (!UIHelper.ANIMATIONS) {
            UIHelper.printHeader("C I N E X", EmojiConstants.CINEMA, BrandColors.CINEX_GOLD);
            System.out.println(UIHelper.centerLine("YOUR PREMIUM CINEMA EXPERIENCE"));
            return;
        }
        UIHelper.hideCursor();

        String[] art = { "______         ______        __    __        ________        __    __ ",
                " /      \\       /      |      /  \\  /  |      /        |      /  |  /  |",
                "/$$$$$$  |      $$$$$$/       $$  \\ $$ |      $$$$$$$$/       $$ |  $$ |",
                "$$ |  $$/         $$ |        $$$  \\$$ |      $$ |__          $$  \\/$$/ ",
                "$$ |              $$ |        $$$$  $$ |      $$    |          $$  $$<  ",
                "$$ |   __         $$ |        $$ $$ $$ |      $$$$$/            $$$$  \\ ",
                "$$ \\__/  |       _$$ |_       $$ |$$$$ |      $$ |_____        $$ /$$  |",
                "$$    $$/       / $$   |      $$ | $$$ |      $$       |      $$ |  $$ |",
                " $$$$$$/        $$$$$$/       $$/   $$/       $$$$$$$$/       $$/   $$/ ", "",
                "YOUR PREMIUM CINEMA EXPERIENCE", "", };

        String[] glowSeq = { BrandColors.ansi("38;5;220"), BrandColors.ansi("38;5;222"),
                BrandColors.ansi("38;5;224"), BrandColors.ansi("38;5;226"), BrandColors.ansi("38;5;227") };

        for (int g = 0; g < glowSeq.length; g++) {
            if (g > 0)
                System.out.print("\033[H");
            System.out.println();
            for (String line : art) {
                System.out.println(
                        UIHelper.centerLine(glowSeq[g] + BrandColors.BOLD + line + BrandColors.RESET));
            }
            UIHelper.sleep(200);
        }
        UIHelper.sleep(800);
        for (int g = glowSeq.length - 1; g >= 0; g--) {
            System.out.print("\033[H");
            System.out.println();
            for (String line : art) {
                System.out.println(
                        UIHelper.centerLine(glowSeq[g] + BrandColors.BOLD + line + BrandColors.RESET));
            }
            UIHelper.sleep(150);
        }

        UIHelper.clearScreen();
        System.out.println();
        System.out.println();
        System.out.println(
                UIHelper.centerLine(BrandColors.CINEX_GOLD + "Loading CineX..." + BrandColors.RESET));
        System.out.println();
        loadingBar(2000);
        UIHelper.showCursor();
    }

    private static void loadingBar(int ms) {
        int steps = 20, bw = 40;
        for (int i = 0; i <= steps; i++) {
            int pct = (i * 100) / steps, filled = (pct * bw) / 100;
            StringBuilder bar = new StringBuilder("[");
            for (int j = 0; j < bw; j++)
                bar.append(j < filled ? "\u2588" : "\u2591");
            bar.append("] ").append(pct).append("%");
            System.out.print(
                    "\r" + UIHelper.centerLine(BrandColors.YELLOW + bar.toString() + BrandColors.RESET));
            UIHelper.sleep(ms / steps);
        }
        System.out.println("\n");
    }

    // ==================== CLOCK ====================

    private static void showClock() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy  |  hh:mm:ss a"));
        System.out.println(UIHelper.centerLine(BrandColors.CYAN + BrandColors.BOLD + "  "
                + EmojiConstants.CLOCK + "  " + now + "  " + BrandColors.RESET));
        System.out.println();
    }

    // ==================== MAIN MENU ====================

    private int showMainMenu() {
        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader("C I N E X", EmojiConstants.CINEMA, BrandColors.CINEX_GOLD);
        printUserInfo();
        System.out.println();
        String[] opts = { "Book Movie Tickets", "My Bookings", "My Profile", "Logout" };
        UIHelper.printMenuOptions(opts);
        UIHelper.printSeparator(BrandColors.CINEX_GOLD);
        return UIHelper.getIntInput("Select option", 1, 4);
    }

    private void printUserInfo() {
        UIHelper.printStatusBar("  " + currentUser.getFullName(),
                "Loyalty Points: " + currentUser.getLoyaltyPoints() + " pts",
                "Spent: Rs." + money(currentUser.getTotalSpent()) + "  ");
    }

    // ==================== MOVIE SELECTION ====================

    private void handleMovieSelection() {
        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader("NOW SHOWING", EmojiConstants.CINEMA, BrandColors.CINEX_GOLD);
        System.out.println();

        for (int i = 0; i < allMovies.length; i++) {
            Movie m = allMovies[i];
            String num = "  [" + (i + 1) + "]";
            String title = String.format("%-35s", truncate(m.getTitle(), 35));
            String stars = String.format("%-5s", m.getStarRating());
            String rating = String.format("%.1f/5", m.getImdbRating());
            String cert = String.format("%-3s", m.getCertification());
            String dur = String.format("%d mins", m.getDuration());
            String lang = String.format("%-8s", m.getLanguage());
            String d3 = m.is3D() ? " [3D]" : "";
            System.out.println(UIHelper.centerLine(num + "  " + title + " " + stars + " " + rating + " "
                    + cert + " " + dur + " " + lang + d3));
        }
        System.out.println(UIHelper.centerLine("  [" + (allMovies.length + 1) + "]  Back to Main Menu"));
        System.out.println();

        int mc = UIHelper.getIntInput("Select movie", 1, allMovies.length + 1);
        if (mc == allMovies.length + 1)
            return;

        Movie selectedMovie = allMovies[mc - 1];

        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader(selectedMovie.getTitle(), EmojiConstants.CINEMA, BrandColors.CINEX_GOLD);
        System.out.println();
        String[] dateOpts = { "Today", "Tomorrow", "Day After Tomorrow" };
        UIHelper.printMenuOptions(dateOpts);
        int dc = UIHelper.getIntInput("Select date", 1, 3);
        int daysAhead = dc - 1;
        LocalDate selectedDate = LocalDate.now().plusDays(daysAhead);

        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader(selectedMovie.getTitle(), EmojiConstants.CINEMA, BrandColors.CINEX_GOLD);
        System.out.println();
        System.out.println(UIHelper.centerLine("    " + EmojiConstants.CALENDAR + " "
                + selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))));
        System.out.println();
        System.out.println("    Available at:");
        System.out.println();

        List<CinemaScreen> available = new ArrayList<>();
        String currentCinema = "";
        int counter = 0;

        for (Multiplex cinema : cinemas) {
            for (Screen screen : cinema.getScreens()) {
                List<ShowTime> shows = bookableShows(cinema, screen, selectedMovie, selectedDate);
                if (!shows.isEmpty()) {
                    available.add(new CinemaScreen(cinema, screen));
                    if (!cinema.getName().equals(currentCinema)) {
                        currentCinema = cinema.getName();
                        if (counter > 0)
                            System.out.println();
                        System.out.println(UIHelper.centerLine("    " + cinema.getBrandColor()
                                + BrandColors.BOLD + cinema.getEmoji() + " " + cinema.getName() + " - "
                                + cinema.getLocation() + BrandColors.RESET));
                    }
                    counter++;
                    ShowTime st = shows.getFirst();
                    System.out.println(UIHelper.centerLine(String.format("        %-2d. %-20s  |  Next: %-8s",
                            counter, screen.getScreenType(), st.getTime())));
                }
            }
        }

        if (available.isEmpty()) {
            UIHelper.showWarning("No shows available!");
            UIHelper.pressEnterToContinue();
            return;
        }

        System.out.println();
        System.out.println(UIHelper.centerLine("    [" + (available.size() + 1) + "]  Back"));
        System.out.println();

        int sc = UIHelper.getIntInput("Select cinema/screen", 1, available.size() + 1);
        if (sc == available.size() + 1)
            return;

        CinemaScreen selected = available.get(sc - 1);
        showShowtimeSelection(selected.cinema(), selected.screen(), selectedMovie, selectedDate);
    }

    private void showShowtimeSelection(Multiplex cinema, Screen screen, Movie movie, LocalDate date) {
        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader(cinema.getName() + " - " + screen.getScreenType(), EmojiConstants.CINEMA,
                cinema.getBrandColor());

        System.out.println(UIHelper.centerLine("    " + EmojiConstants.CINEMA + " " + movie.getTitle()));
        System.out.println(UIHelper.centerLine("    " + movie.getStarRating() + " " + movie.getImdbRating()
                + "/5 | " + movie.getCertification() + " | " + movie.getDuration() + " mins | "
                + movie.getLanguage() + (movie.is3D() ? " [3D]" : "")));
        System.out.println(UIHelper.centerLine("    " + EmojiConstants.CALENDAR + " "
                + date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))));
        System.out.println();

        List<ShowTime> avail = bookableShows(cinema, screen, movie, date);

        if (avail.isEmpty()) {
            UIHelper.showWarning("No shows available!");
            UIHelper.pressEnterToContinue();
            return;
        }

        String[] opts = new String[avail.size() + 1];
        for (int i = 0; i < avail.size(); i++) {
            ShowTime st = avail.get(i);
            Screening screening = screening(cinema, screen, movie, date, st);
            int capacity = screen.getRows() * screen.getCols();
            int free = capacity - store.getBookedSeats(screening).size();
            opts[i] = String.format("%-10s %-10s %s  %s", st.getTime(), st.getLabel(),
                    st.getAvailabilityBar(free, capacity), TimeService.getTimeUntil(screening.startsAt()));
        }
        opts[avail.size()] = "Back";
        UIHelper.printMenuOptions(opts);

        int stc = UIHelper.getIntInput("Select showtime", 1, opts.length);
        if (stc == opts.length)
            return;

        ShowTime selSt = avail.get(stc - 1);
        Screening screening = screening(cinema, screen, movie, date, selSt);
        List<String> alreadyBooked = store.getBookedSeats(screening);
        int maxSeats = Math.min(10, screen.getRows() * screen.getCols() - alreadyBooked.size());
        int tickets = UIHelper.getIntInput("How many seats?", 1, maxSeats);
        SeatLayout layout = new SeatLayout(screen.getRows(), screen.getCols(), alreadyBooked);
        layout.interactiveSelect(tickets);
        if (layout.getSelectedSeats().isEmpty())
            return;

        Reward reward = selectReward();

        // Food
        CinemaFoodCounter food = new CinemaFoodCounter();
        UIHelper.clearScreen();
        showClock();
        System.out.println();
        System.out.println(UIHelper
                .centerLine(BrandColors.CYAN + "+" + UIHelper.repeatChar('-', 60) + "+" + BrandColors.RESET));
        System.out.println(UIHelper.centerLine(BrandColors.CYAN + "|" + BrandColors.RESET
                + UIHelper.centerInBox("PRE-BOOK SNACKS?", 60) + BrandColors.CYAN + "|" + BrandColors.RESET));
        System.out.println(UIHelper
                .centerLine(BrandColors.CYAN + "+" + UIHelper.repeatChar('-', 60) + "+" + BrandColors.RESET));
        System.out.println();
        System.out.println(UIHelper.centerLine(
                BrandColors.GREEN_BRIGHT + "[1] Yes - Browse Food Menu (Save 10%!)" + BrandColors.RESET));
        System.out.println(
                UIHelper.centerLine(BrandColors.RED_BRIGHT + "[2] No - Skip to Payment" + BrandColors.RESET));

        if (UIHelper.getIntInput("Pre-book snacks?", 1, 2) == 1) {
            food.interactiveOrder();
        }

        // Billing
        double ticketTotal = layout.getTotalPrice();
        double foodTotal = food.getTotal();
        double fd = foodTotal > 0 ? foodTotal * 0.10 : 0;
        double loyaltyDiscount = Math.min(reward.discount, ticketTotal + foodTotal - fd);
        double billSubtotal = ticketTotal + foodTotal - fd - loyaltyDiscount;

        Bill bill = BillingEngine.calculate(billSubtotal);

        UIHelper.clearScreen();
        showClock();
        UIHelper.printBox("BOOKING SUMMARY", buildReceipt(cinema.getName(), screen, movie, screening, layout,
                food, bill, fd, loyaltyDiscount, reward.points), BrandColors.CINEX_GOLD);

        if (!selSt.canBookAt(screening.startsAt(), LocalDateTime.now())) {
            UIHelper.showWarning("This show is now too close to its start time.");
        } else if (PaymentGateway.process(bill.getFinalAmount())) {
            Booking booking = new Booking(currentUser.getUserId(), screening, layout.getSelectedSeats(),
                    bill.getFinalAmount(), movie.getDuration());
            int earned = store.confirmBooking(currentUser, booking, reward.points);
            UIHelper.showSuccess("Payment Successful! Booking Confirmed! Earned " + earned + " points!");
        }
        UIHelper.pressEnterToContinue();
    }

    private Reward selectReward() {
        int points = currentUser.getLoyaltyPoints();
        List<Reward> options = Arrays.stream(Reward.values()).filter(reward -> reward.points <= points)
                .toList();
        if (options.size() == 1)
            return Reward.NONE;

        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader("LOYALTY REWARDS", EmojiConstants.TICKET, BrandColors.CINEX_GOLD);
        UIHelper.printCentered("Available points: " + points, BrandColors.YELLOW);
        UIHelper.printMenuOptions(options.stream().map(Reward::menuLabel).toArray(String[]::new));
        return options.get(UIHelper.getIntInput("Select option", 1, options.size()) - 1);
    }

    private enum Reward {
        FIFTY(50, 300), TWENTY(20, 100), TEN(10, 50), NONE(0, 0);

        private final int points;
        private final int discount;

        Reward(int points, int discount) {
            this.points = points;
            this.discount = discount;
        }

        String menuLabel() {
            if (this == NONE)
                return "Skip - Don't redeem";
            return "Redeem " + points + " pts for up to Rs." + discount + " off";
        }
    }

    private static String[] buildReceipt(String cinema, Screen screen, Movie movie, Screening screening,
            SeatLayout layout, CinemaFoodCounter food, Bill bill, double fd, double loyaltyDisc,
            int ptsRedeemed) {
        List<String> lines = new ArrayList<>();
        lines.add(EmojiConstants.CINEMA + " " + movie.getTitle());
        lines.add("Cinema: " + cinema + " | " + screen.getScreenType());
        lines.add("Show: " + screening.startsAt().format(SHOW_DATE_TIME));
        lines.add("");
        lines.add("-- TICKETS --");
        lines.add("Seats: " + String.join(", ", layout.getSelectedSeats()));
        lines.add("Tickets: Rs." + money(layout.getTotalPrice()));
        if (!food.isEmpty()) {
            lines.add("");
            lines.add("-- FOOD --");
            for (String fl : food.getReceiptLines())
                lines.add(fl);
            lines.add("Food Discount (10%): -Rs." + money(fd));
        }
        if (loyaltyDisc > 0) {
            lines.add("");
            lines.add("-- LOYALTY POINTS --");
            lines.add("Redeemed " + ptsRedeemed + " pts = -Rs." + money(loyaltyDisc));
        }
        lines.add("");
        lines.add("Subtotal: Rs." + money(bill.getSubtotal()));
        if (bill.getDiscount() > 0)
            lines.add("Discount: -Rs." + money(bill.getDiscount()));
        lines.add("GST: Rs." + money(bill.getGst()));
        lines.add("TOTAL: Rs." + money(bill.getFinalAmount()));
        return lines.toArray(new String[0]);
    }

    private record CinemaScreen(Multiplex cinema, Screen screen) {
    }

    private static final DateTimeFormatter SHOW_DATE_TIME = DateTimeFormatter
            .ofPattern("dd MMM yyyy | hh:mm a");

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }

    private Screening screening(Multiplex cinema, Screen screen, Movie movie, LocalDate date, ShowTime show) {
        return new Screening(cinema.getName(), screen.getScreenNumber(), movie.getTitle(),
                date.atTime(show.startTime()));
    }

    private List<ShowTime> bookableShows(Multiplex cinema, Screen screen, Movie movie, LocalDate date) {
        LocalDateTime now = LocalDateTime.now();
        int capacity = screen.getRows() * screen.getCols();
        return screen.getShowtimes().stream().filter(show -> {
            Screening screening = screening(cinema, screen, movie, date, show);
            return show.canBookAt(screening.startsAt(), now)
                    && store.getBookedSeats(screening).size() < capacity;
        }).toList();
    }

    private void showMyBookings() {
        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader("MY BOOKINGS", EmojiConstants.TICKET, BrandColors.CINEX_GOLD);
        List<Booking> bookings = store.getUserBookings(currentUser.getUserId());
        if (bookings.isEmpty()) {
            System.out.println(UIHelper.centerLine("No bookings yet!"));
        } else {
            for (int i = bookings.size() - 1; i >= 0; i--) {
                Booking b = bookings.get(i);
                UIHelper.printBox("Booking #" + b.getBookingId(),
                        new String[] { EmojiConstants.CINEMA + " " + b.getMovieTitle(),
                                b.getMultiplexName() + " | Screen " + b.getScreenNumber(),
                                b.getScreening().startsAt().format(SHOW_DATE_TIME),
                                "Seats: " + String.join(", ", b.getSeats()),
                                "Status: " + b.getStatus() + " | " + b.getTimeUntilMovie(),
                                "Amount: Rs." + money(b.getTotalAmount()) },
                        BrandColors.CINEX_BLUE);
                System.out.println();
            }
        }
        UIHelper.pressEnterToContinue();
    }

    private void showProfile() {
        UIHelper.clearScreen();
        showClock();
        UIHelper.printHeader("MY PROFILE", EmojiConstants.PROFILE, BrandColors.CINEX_GOLD);
        UIHelper.printBox("ACCOUNT",
                new String[] { "Name: " + currentUser.getFullName(), "Email: " + currentUser.getEmail(),
                        "Phone: " + currentUser.getPhone(),
                        "Loyalty Points: " + currentUser.getLoyaltyPoints() + " pts",
                        "Total Spent: Rs." + String.format("%.2f", currentUser.getTotalSpent()) },
                BrandColors.CINEX_BLUE);
        UIHelper.pressEnterToContinue();
    }

    private void logout() {
        if (UIHelper.confirm("Logout?")) {
            endSession();
            UIHelper.showInfo("Logged out successfully!");
        }
    }

    private void endSession() {
        if (currentUser != null) {
            store.removeActiveSession(currentUser.getUserId());
            currentUser.setLoggedIn(false);
            currentUser = null;
        }
    }

    private static String truncate(String text, int maxLen) {
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }
}
