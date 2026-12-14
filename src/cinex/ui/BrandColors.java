package cinex.ui;

public final class BrandColors {
    private BrandColors() {
    }

    public static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("cinex.ansi", "false"));

    public static String ansi(String code) {
        return ENABLED ? "\u001B[" + code + "m" : "";
    }

    public static final String RESET = ansi("0");

    // CineX Theme
    public static final String CINEX_GOLD = ansi("38;5;220");
    public static final String CINEX_BLUE = ansi("38;5;33");
    public static final String CINEX_CYAN = ansi("38;5;51");

    // Cinema Brands
    public static final String PVR_RED = ansi("38;5;196");
    public static final String AMB_ORANGE = ansi("38;5;208");
    public static final String MOVIEMAX_PURPLE = ansi("38;5;129");

    // Basic Colors
    public static final String RED = ansi("31");
    public static final String GREEN = ansi("32");
    public static final String YELLOW = ansi("93");
    public static final String CYAN = ansi("36");
    public static final String WHITE = ansi("97");
    public static final String MAGENTA = ansi("35");

    // Bright
    public static final String RED_BRIGHT = ansi("91");
    public static final String GREEN_BRIGHT = ansi("92");

    // Effects
    public static final String BOLD = ansi("1");
    public static final String DIM = ansi("2");
    public static final String UNDERLINE = ansi("4");
    public static final String BLINK = ansi("5");
}
