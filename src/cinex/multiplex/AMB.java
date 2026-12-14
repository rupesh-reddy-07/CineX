package cinex.multiplex;

import cinex.ui.BrandColors;

public final class AMB extends Multiplex {

    public AMB() {
        super("AMB Cinemas", "Kondapur", BrandColors.AMB_ORANGE);
        setupScreens();
    }

    private void setupScreens() {
        Screen s1 = new Screen(1, "IMAX EXPERIENCE", 10, 13);
        s1.addShowtime(new ShowTime("09:30 AM", "Morning"));
        s1.addShowtime(new ShowTime("12:30 PM", "Matinee"));
        s1.addShowtime(new ShowTime("03:30 PM", "Evening"));
        s1.addShowtime(new ShowTime("06:30 PM", "Night"));
        s1.addShowtime(new ShowTime("09:30 PM", "Late Night"));
        addScreen(s1);

        Screen s2 = new Screen(2, "4K DIGITAL", 8, 10);
        s2.addShowtime(new ShowTime("10:30 AM", "Morning"));
        s2.addShowtime(new ShowTime("01:30 PM", "Matinee"));
        s2.addShowtime(new ShowTime("04:30 PM", "Evening"));
        s2.addShowtime(new ShowTime("07:30 PM", "Night"));
        s2.addShowtime(new ShowTime("10:30 PM", "Late Night"));
        addScreen(s2);

        Screen s3 = new Screen(3, "GOLD CLASS", 6, 8);
        s3.addShowtime(new ShowTime("11:00 AM", "Morning"));
        s3.addShowtime(new ShowTime("02:00 PM", "Matinee"));
        s3.addShowtime(new ShowTime("05:00 PM", "Evening"));
        s3.addShowtime(new ShowTime("08:00 PM", "Night"));
        s3.addShowtime(new ShowTime("11:00 PM", "Late Night"));
        addScreen(s3);
    }
}
