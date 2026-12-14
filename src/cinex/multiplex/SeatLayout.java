package cinex.multiplex;

import cinex.ui.BrandColors;

import cinex.ui.UIHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SeatLayout {

    private static final String AVAILABLE_COLOR = BrandColors.ansi("38;5;46");
    private static final String BOOKED_COLOR = BrandColors.ansi("38;5;240");
    private static final String SELECTED_COLOR = BrandColors.ansi("38;5;226");
    private static final String PLATINUM_COLOR = BrandColors.ansi("38;5;201");
    private static final String GOLD_COLOR = BrandColors.ansi("38;5;220");
    private static final String NORMAL_COLOR = BrandColors.ansi("38;5;51");
    private static final String RESET = BrandColors.ansi("0");
    private static final String BOLD = BrandColors.ansi("1");

    private boolean[][] seats;
    private boolean[][] selected;
    private int[][] categories;
    private final String[] rowLabels;
    private final String[] categoryNames;
    private final double[] categoryPrices;
    private final int rows, cols;

    public SeatLayout(int rows, int cols) {
        this(rows, cols, new ArrayList<String>());
    }

    public SeatLayout(int rows, int cols, List<String> alreadyBooked) {
        this.rows = rows;
        this.cols = cols;
        seats = new boolean[rows][cols];
        selected = new boolean[rows][cols];
        categories = new int[rows][cols];

        rowLabels = new String[rows];
        for (int i = 0; i < rows; i++)
            rowLabels[i] = String.valueOf((char) ('A' + i));

        categoryNames = new String[] { "PLATINUM", "GOLD", "LOUNGERS" };
        categoryPrices = new double[] { 350.0, 250.0, 200.0 };

        int frontRows = rows / 3;
        int midRows = rows / 3;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                seats[i][j] = true;
                selected[i][j] = false;
                if (i < frontRows)
                    categories[i][j] = 2;
                else if (i < frontRows + midRows)
                    categories[i][j] = 1;
                else
                    categories[i][j] = 0;
            }
        }

        // Mark already booked seats from DataStore
        if (alreadyBooked != null) {
            for (String seatCode : alreadyBooked) {
                if (seatCode != null && seatCode.length() >= 2) {
                    int r = seatCode.charAt(0) - 'A';
                    int c;
                    try {
                        c = Integer.parseInt(seatCode.substring(1)) - 1;
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    if (r >= 0 && r < rows && c >= 0 && c < cols) {
                        seats[r][c] = false;
                    }
                }
            }
        }
    }

    public void toggleSelect(int row, int col) {
        if (seats[row][col])
            selected[row][col] = !selected[row][col];
    }

    public List<String> getSelectedSeats() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (selected[i][j])
                    list.add(rowLabels[i] + (j + 1));
        return list;
    }

    public int getSelectedCount() {
        return getSelectedSeats().size();
    }

    public double getTotalPrice() {
        double total = 0;
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (selected[i][j])
                    total += categoryPrices[categories[i][j]];
        return total;
    }

    public void clearSelection() {
        for (int i = 0; i < rows; i++)
            Arrays.fill(selected[i], false);
    }

    public void display() {
        int gridW = cols * 3 + 2;

        System.out.println();
        String screen = "+" + repeatChar('-', gridW) + "+";
        System.out.println(UIHelper.centerLine(screen));
        System.out.println(UIHelper.centerLine("|" + padBoth("SCREEN THIS WAY", gridW) + "|"));
        System.out.println(UIHelper.centerLine(screen));
        System.out.println();

        StringBuilder header = new StringBuilder("      ");
        for (int j = 1; j <= cols; j++)
            header.append(String.format("%2d ", j));
        System.out.println(UIHelper.centerLine(header.toString()));
        System.out.println();

        int curCat = -1;
        for (int i = 0; i < rows; i++) {
            if (categories[i][0] != curCat) {
                curCat = categories[i][0];
                System.out.println();
                String catColor = (curCat == 0) ? PLATINUM_COLOR : (curCat == 1) ? GOLD_COLOR : NORMAL_COLOR;
                String catLabel = "---- " + categoryNames[curCat] + " (Rs." + (int) categoryPrices[curCat]
                        + ") ----";
                System.out.println(UIHelper.centerLine(catColor + BOLD + catLabel + RESET));
            }

            StringBuilder row = new StringBuilder("   " + rowLabels[i] + "  |");
            for (int j = 0; j < cols; j++) {
                if (!seats[i][j])
                    row.append(BOOKED_COLOR).append("[X]").append(RESET);
                else if (selected[i][j])
                    row.append(SELECTED_COLOR).append(BOLD).append("[*]").append(RESET);
                else
                    row.append(AVAILABLE_COLOR).append("[ ]").append(RESET);
            }
            row.append("|  ").append(rowLabels[i]);
            System.out.println(UIHelper.centerLine(row.toString()));
        }
        System.out.println();

        String legend = AVAILABLE_COLOR + "[ ] Available" + RESET + "     " + SELECTED_COLOR + BOLD
                + "[*] Selected" + RESET + "     " + BOOKED_COLOR + "[X] Booked" + RESET;
        System.out.println(UIHelper.centerLine(legend));

        String prices = PLATINUM_COLOR + "PLATINUM Rs.350" + RESET + "  " + GOLD_COLOR + "GOLD Rs.250" + RESET
                + "  " + NORMAL_COLOR + "LOUNGERS Rs.200" + RESET;
        System.out.println(UIHelper.centerLine(prices));

        List<String> sel = getSelectedSeats();
        if (!sel.isEmpty()) {
            System.out.println();
            String box = "+" + repeatChar('-', 50) + "+";
            System.out.println(UIHelper.centerLine(box));
            System.out
                    .println(UIHelper.centerLine("|  Seats: " + padRight(String.join(", ", sel), 44) + "|"));
            System.out.println(UIHelper.centerLine(
                    "|  Total: Rs." + String.format("%.0f", getTotalPrice()) + padRight("", 36) + "|"));
            System.out.println(UIHelper.centerLine(box));
        }
    }

    public void interactiveSelect(int maxSeats) {

        while (getSelectedCount() < maxSeats) {
            UIHelper.clearScreen();
            display();

            int remaining = maxSeats - getSelectedCount();
            System.out.println();
            String input = UIHelper
                    .getInput("Seats (A5 or A5,A6,A7, " + remaining + " left) | DONE | CLEAR | CANCEL")
                    .strip().toUpperCase(Locale.ROOT);
            if (input.equals("CANCEL")) {
                clearSelection();
                return;
            }

            if (input.isEmpty())
                continue;
            if (input.equals("DONE") || input.equals("D")) {
                if (getSelectedCount() == 0) {
                    UIHelper.showWarning("Select at least 1 seat!");
                    continue;
                }
                break;
            }
            if (input.equals("CLEAR") || input.equals("C")) {
                clearSelection();
                continue;
            }

            String[] parts = input.split(",");
            for (String part : parts) {
                part = part.trim();
                if (getSelectedCount() >= maxSeats)
                    break;
                if (part.length() >= 2) {
                    int row = part.charAt(0) - 'A';
                    int col;
                    try {
                        col = Integer.parseInt(part.substring(1)) - 1;
                    } catch (NumberFormatException e) {
                        UIHelper.showWarning("Invalid seat: " + part);
                        continue;
                    }

                    if (row >= 0 && row < rows && col >= 0 && col < cols) {
                        if (!seats[row][col])
                            UIHelper.showError(part + " already booked!");
                        else if (!selected[row][col])
                            toggleSelect(row, col);
                    } else {
                        UIHelper.showWarning("Invalid seat: " + part);
                    }
                } else {
                    UIHelper.showWarning("Invalid seat: " + part);
                }
            }
        }
    }

    private static String repeatChar(char c, int t) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t; i++)
            sb.append(c);
        return sb.toString();
    }

    private static String padBoth(String t, int w) {
        int p = (w - t.length()) / 2, e = (w - t.length()) % 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p; i++)
            sb.append(" ");
        sb.append(t);
        for (int i = 0; i < p + e; i++)
            sb.append(" ");
        return sb.toString();
    }

    private static String padRight(String t, int w) {
        if (t.length() >= w)
            return t;
        StringBuilder sb = new StringBuilder(t);
        for (int i = t.length(); i < w; i++)
            sb.append(" ");
        return sb.toString();
    }
}
