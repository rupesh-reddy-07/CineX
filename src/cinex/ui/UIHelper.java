package cinex.ui;

import java.io.Console;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

public final class UIHelper {
    private UIHelper() {
    }

    public static final boolean ANIMATIONS = BrandColors.ENABLED && !Boolean.getBoolean("cinex.noDelay");

    public static final class EndOfInput extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static String readLine() {
        if (CONSOLE != null) {
            String line = CONSOLE.readLine();
            if (line != null)
                return line;
        } else if (SCANNER.hasNextLine()) {
            return SCANNER.nextLine();
        }
        throw new EndOfInput();
    }

    private static final Console CONSOLE = System.console();
    private static final Scanner SCANNER = CONSOLE == null ? new Scanner(System.in) : null;
    public static final int CONSOLE_WIDTH = 156;
    public static final int BOX_WIDTH = 90;

    // ==================== SCREEN ====================

    public static void clearScreen() {
        if (BrandColors.ENABLED)
            System.out.print("\033[H\033[2J");
    }

    public static void sleep(int millis) {
        if (!ANIMATIONS)
            return;
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void hideCursor() {
        if (BrandColors.ENABLED)
            System.out.print("\033[?25l");
    }

    public static void showCursor() {
        if (BrandColors.ENABLED)
            System.out.print("\033[?25h");
    }

    // ==================== CENTERING ====================

    public static int visibleLength(String text) {
        return text.replaceAll("\u001B\\[[;\\d]*m", "").length();
    }

    public static String centerLine(String text) {
        int pad = (CONSOLE_WIDTH - visibleLength(text)) / 2;
        if (pad < 0)
            pad = 0;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++)
            sb.append(" ");
        return sb.append(text).toString();
    }

    public static String centerInBox(String text, int boxWidth) {
        int len = visibleLength(text);
        int pad = (boxWidth - len) / 2;
        int extra = (boxWidth - len) % 2;
        if (pad < 0)
            pad = 0;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++)
            sb.append(" ");
        sb.append(text);
        for (int i = 0; i < pad + extra; i++)
            sb.append(" ");
        return sb.toString();
    }

    public static void printCentered(String text, String color) {
        System.out.println(centerLine(color + text + BrandColors.RESET));
    }

    // ==================== BOXES ====================

    public static void printHeader(String title, String emoji, String borderColor) {
        String full = emoji + " " + title + " " + emoji;
        int boxW = Math.min(BOX_WIDTH, visibleLength(full) + 10);

        String top = borderColor + "╔" + repeatChar('═', boxW - 2) + "╗" + BrandColors.RESET;
        String mid = borderColor + "║" + BrandColors.RESET
                + centerInBox(BrandColors.BOLD + full + BrandColors.RESET, boxW - 2) + borderColor + "║"
                + BrandColors.RESET;
        String bot = borderColor + "╚" + repeatChar('═', boxW - 2) + "╝" + BrandColors.RESET;

        System.out.println();
        System.out.println(centerLine(top));
        System.out.println(centerLine(mid));
        System.out.println(centerLine(bot));
        System.out.println();
    }

    public static void printBox(String title, String[] content, String borderColor) {
        int boxW = BOX_WIDTH;
        if (content != null) {
            for (String line : content)
                boxW = Math.max(boxW, visibleLength(line) + 4);
        }

        String top = borderColor + "┌" + repeatChar('─', boxW - 2) + "┐" + BrandColors.RESET;
        System.out.println(centerLine(top));

        if (title != null && !title.isEmpty()) {
            String t = borderColor + "│" + BrandColors.RESET
                    + centerInBox(BrandColors.BOLD + title + BrandColors.RESET, boxW - 2) + borderColor + "│"
                    + BrandColors.RESET;
            System.out.println(centerLine(t));
            String sep = borderColor + "├" + repeatChar('─', boxW - 2) + "┤" + BrandColors.RESET;
            System.out.println(centerLine(sep));
        }

        if (content != null) {
            for (String line : content) {
                int right = boxW - visibleLength(line) - 3;
                if (right < 0)
                    right = 0;
                String cl = borderColor + "│" + BrandColors.RESET + " " + line + repeatChar(' ', right)
                        + borderColor + "│" + BrandColors.RESET;
                System.out.println(centerLine(cl));
            }
        }

        String bot = borderColor + "└" + repeatChar('─', boxW - 2) + "┘" + BrandColors.RESET;
        System.out.println(centerLine(bot));
    }

    public static void printDivider(String text, String color) {
        int rem = BOX_WIDTH - text.length() - 4;
        int left = rem / 2, right = rem - left;
        String d = color + repeatChar('─', left) + " " + BrandColors.BOLD + text + BrandColors.RESET + color
                + " " + repeatChar('─', right) + BrandColors.RESET;
        System.out.println(centerLine(d));
    }

    public static void printSeparator(String color) {
        System.out.println(centerLine(color + repeatChar('─', BOX_WIDTH) + BrandColors.RESET));
    }

    // ==================== MENU ====================

    public static void printMenuOptions(String[] options) {
        for (int i = 0; i < options.length; i++) {
            System.out.println("    [" + (i + 1) + "] " + options[i]);
        }
    }

    public static void printStatusBar(String left, String center, String right) {
        int w = CONSOLE_WIDTH / 3;
        String l = String.format("%-" + w + "s", left);
        String c = centerInBox(center, w);
        String r = String.format("%" + w + "s", right);
        String bar = l + c + r;
        String sep = BrandColors.CINEX_GOLD + repeatChar('─', CONSOLE_WIDTH) + BrandColors.RESET;
        System.out.println(sep);
        System.out.println(BrandColors.CYAN + bar + BrandColors.RESET);
        System.out.println(sep);
    }

    // ==================== INPUT ====================

    public static String getInput(String prompt) {
        System.out.print(BrandColors.MAGENTA + "\n> " + prompt + ": " + BrandColors.RESET);
        return readLine();
    }

    public static String getPassword(String prompt) {
        if (CONSOLE == null)
            return getInput(prompt);
        char[] password = CONSOLE.readPassword("%n> %s: ", prompt);
        if (password == null)
            throw new EndOfInput();
        try {
            return new String(password);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public static int getIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(BrandColors.MAGENTA + "\n> " + prompt + ": " + BrandColors.RESET);
                int v = Integer.parseInt(readLine().strip());
                if (v >= min && v <= max)
                    return v;
                System.out.println(BrandColors.RED + "  Enter " + min + "-" + max + BrandColors.RESET);
            } catch (NumberFormatException e) {
                System.out.println(BrandColors.RED + "  Enter a number" + BrandColors.RESET);
            }
        }
    }

    public static boolean confirm(String message) {
        while (true) {
            String answer = getInput(message + " (Y/N)").strip().toLowerCase(Locale.ROOT);
            switch (answer) {
            case "y", "yes":
                return true;
            case "n", "no":
                return false;
            default:
                showWarning("Enter Y or N.");
            }
        }
    }

    public static void pressEnterToContinue() {
        System.out.print(BrandColors.CYAN + "\nPress ENTER to continue..." + BrandColors.RESET);
        readLine();
    }

    // ==================== NOTIFICATIONS ====================

    public static void showSuccess(String message) {
        System.out.println(
                BrandColors.GREEN + "\n" + EmojiConstants.SUCCESS + " " + message + BrandColors.RESET);
        sleep(1000);
    }

    public static void showError(String message) {
        System.out.println(BrandColors.RED + "\n" + EmojiConstants.ERROR + " " + message + BrandColors.RESET);
        sleep(1500);
    }

    public static void showWarning(String message) {
        System.out.println(
                BrandColors.YELLOW + "\n" + EmojiConstants.WARNING + " " + message + BrandColors.RESET);
        sleep(1000);
    }

    public static void showInfo(String message) {
        System.out.println(BrandColors.CYAN + "\n" + EmojiConstants.INFO + " " + message + BrandColors.RESET);
        sleep(800);
    }

    // ==================== UTILITY ====================

    public static String repeatChar(char c, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++)
            sb.append(c);
        return sb.toString();
    }
}
