package cinex.ui;

public final class EmojiConstants {
    private EmojiConstants() {
    }

    public static final String CINEMA = "\uD83C\uDFAC";
    public static final String POPCORN = "\uD83C\uDF7F";
    public static final String TICKET = "\uD83C\uDFAB";
    public static final String SEAT = "\uD83D\uDCBA";
    public static final String STAR = "\u2B50";
    public static final String SUCCESS = "\u2705";
    public static final String ERROR = "\u274C";
    public static final String WARNING = "\u26A0";
    public static final String INFO = "\u2139";
    public static final String MONEY = "\uD83D\uDCB0";
    public static final String CLOCK = "\uD83D\uDD52";
    public static final String CALENDAR = "\uD83D\uDCC5";
    public static final String PHONE = "\uD83D\uDCF1";
    public static final String EMAIL = "\uD83D\uDCE7";
    public static final String LOCK = "\uD83D\uDD12";
    public static final String PROFILE = "\uD83D\uDC64";
    public static final String FOOD = "\uD83C\uDF54";
    public static final String DRINK = "\uD83E\uDD64";
    public static final String BURGER = "\uD83C\uDF54";
    public static final String FRIES = "\uD83C\uDF5F";
    public static final String COLA = "\uD83E\uDD64";
    public static final String NACHOS = "\uD83C\uDF2E";
    public static final String ICE_CREAM = "\uD83C\uDF66";
    public static final String ARROW = "\uD83D\uDC49";
    public static final String FIRE = "\uD83D\uDD25";
    public static final String PARTY = "\uD83C\uDF89";
    public static final String SPARKLES = "\u2728";

    public static String getStarRating(double rating) {
        StringBuilder stars = new StringBuilder();
        int full = (int) rating;
        boolean half = (rating - full) >= 0.5;
        for (int i = 0; i < full; i++)
            stars.append("*");
        if (half)
            stars.append("+");
        return stars.toString();
    }

    public static String getProgressBar(int percent, int width) {
        int filled = (percent * width) / 100;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < width; i++) {
            bar.append(i < filled ? "\u2588" : "\u2591");
        }
        return bar.toString();
    }
}
