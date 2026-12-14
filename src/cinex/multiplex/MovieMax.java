package cinex.multiplex;

import cinex.ui.BrandColors;

public final class MovieMax extends Multiplex {

    public MovieMax() {
        super("Movie Max", "Hitech City", BrandColors.MOVIEMAX_PURPLE);
        setupScreens();
    }

    private void setupScreens() {
        Screen s1 = new Screen(1, "MEGASCREEN", 12, 15);
        s1.addShowtime(new ShowTime("10:00 AM", "Morning"));
        s1.addShowtime(new ShowTime("01:00 PM", "Matinee"));
        s1.addShowtime(new ShowTime("04:00 PM", "Evening"));
        s1.addShowtime(new ShowTime("07:00 PM", "Night"));
        s1.addShowtime(new ShowTime("10:00 PM", "Late Night"));
        addScreen(s1);

        Screen s2 = new Screen(2, "DOLBY 7.1", 10, 13);
        s2.addShowtime(new ShowTime("09:00 AM", "Morning"));
        s2.addShowtime(new ShowTime("12:00 PM", "Matinee"));
        s2.addShowtime(new ShowTime("03:00 PM", "Evening"));
        s2.addShowtime(new ShowTime("06:00 PM", "Night"));
        s2.addShowtime(new ShowTime("09:00 PM", "Late Night"));
        addScreen(s2);
    }
}
