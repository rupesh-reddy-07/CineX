package cinex.multiplex;

import cinex.ui.BrandColors;

public final class PVR extends Multiplex {

    public PVR() {
        super("PVR Cinemas", "Gachibowli", BrandColors.PVR_RED);
        setupScreens();
    }

    private void setupScreens() {
        Screen s1 = new Screen(1, "BARCO FLAGSHIP", 10, 13);
        s1.addShowtime(new ShowTime("10:15 AM", "Morning"));
        s1.addShowtime(new ShowTime("01:30 PM", "Matinee"));
        s1.addShowtime(new ShowTime("04:45 PM", "Evening"));
        s1.addShowtime(new ShowTime("07:30 PM", "Night"));
        s1.addShowtime(new ShowTime("10:00 PM", "Late Night"));
        addScreen(s1);

        Screen s2 = new Screen(2, "LASER DOLBY ATMOS", 8, 10);
        s2.addShowtime(new ShowTime("10:00 AM", "Morning"));
        s2.addShowtime(new ShowTime("01:00 PM", "Matinee"));
        s2.addShowtime(new ShowTime("04:00 PM", "Evening"));
        s2.addShowtime(new ShowTime("07:00 PM", "Night"));
        s2.addShowtime(new ShowTime("10:00 PM", "Late Night"));
        addScreen(s2);

        Screen s3 = new Screen(3, "HDR BY BARCO", 12, 15);
        s3.addShowtime(new ShowTime("11:00 AM", "Morning"));
        s3.addShowtime(new ShowTime("02:00 PM", "Matinee"));
        s3.addShowtime(new ShowTime("05:00 PM", "Evening"));
        s3.addShowtime(new ShowTime("08:00 PM", "Night"));
        s3.addShowtime(new ShowTime("11:00 PM", "Late Night"));
        addScreen(s3);
    }
}
