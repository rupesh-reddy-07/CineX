package cinex.multiplex;

import java.util.ArrayList;
import java.util.List;

public class Screen {
    private final int screenNumber;
    private final String screenType;
    private final int rows;
    private final int cols;
    private final List<ShowTime> showtimes;

    public Screen(int number, String type, int rows, int cols) {
        this.screenNumber = number;
        this.screenType = type;
        this.rows = rows;
        this.cols = cols;
        this.showtimes = new ArrayList<>();
    }

    public int getScreenNumber() {
        return screenNumber;
    }

    public String getScreenType() {
        return screenType;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<ShowTime> getShowtimes() {
        return List.copyOf(showtimes);
    }

    void addShowtime(ShowTime st) {
        showtimes.add(st);
    }
}
