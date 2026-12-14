package cinex.multiplex;

import cinex.ui.BrandColors;

import cinex.ui.UIHelper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CinemaFoodCounter {

    private final List<FoodItem> menu = new ArrayList<>();
    private final Map<FoodItem, Integer> cart = new LinkedHashMap<>();

    private static final String CYAN = BrandColors.ansi("36");
    private static final String YELLOW = BrandColors.ansi("93");
    private static final String GREEN = BrandColors.ansi("32");
    private static final String RED = BrandColors.ansi("31");
    private static final String RESET = BrandColors.ansi("0");
    private static final String BOLD = BrandColors.ansi("1");
    private static final String PINK = BrandColors.ansi("38;5;201");

    public CinemaFoodCounter() {

        // POPCORN
        menu.add(new FoodItem("Classic Salted Popcorn", 199, "S", "\uD83C\uDF7F", "POPCORN"));
        menu.add(new FoodItem("Classic Salted Popcorn", 299, "M", "\uD83C\uDF7F", "POPCORN"));
        menu.add(new FoodItem("Classic Salted Popcorn", 399, "L", "\uD83C\uDF7F", "POPCORN"));
        menu.add(new FoodItem("Caramel Popcorn", 249, "S", "\uD83C\uDF7F", "POPCORN"));

        // BURGERS
        menu.add(new FoodItem("Chicken Burger", 199, "REG", "\uD83C\uDF54", "BURGERS"));
        menu.add(new FoodItem("Cheese Burger", 249, "REG", "\uD83C\uDF54", "BURGERS"));

        // FRIES
        menu.add(new FoodItem("French Fries", 149, "REG", "\uD83C\uDF5F", "FRIES"));
        menu.add(new FoodItem("Peri Peri Fries", 199, "REG", "\uD83C\uDF5F", "FRIES"));

        // BEVERAGES
        menu.add(new FoodItem("Coca Cola", 99, "400ml", "\uD83E\uDD64", "BEVERAGES"));
        menu.add(new FoodItem("Coca Cola", 149, "600ml", "\uD83E\uDD64", "BEVERAGES"));

        // SNACKS
        menu.add(new FoodItem("Nachos with Salsa", 179, "REG", "\uD83C\uDF2E", "SNACKS"));

        // DESSERTS
        menu.add(new FoodItem("Ice Cream", 89, "SCOOP", "\uD83C\uDF66", "DESSERTS"));
    }

    public double getTotal() {
        return cart.entrySet().stream().mapToDouble(entry -> entry.getKey().price() * entry.getValue()).sum();
    }

    public boolean isEmpty() {
        return cart.isEmpty();
    }

    public String[] getReceiptLines() {
        return cart.entrySet().stream().map(entry -> {
            FoodItem item = entry.getKey();
            int quantity = entry.getValue();
            return item.emoji() + " " + item.name() + " (" + item.size() + ") x" + quantity + " = Rs."
                    + (item.price() * quantity);
        }).toArray(String[]::new);
    }

    public void displayMenu() {
        String borderColor = CYAN;

        System.out.println();
        System.out.println(UIHelper.centerLine(borderColor + "+" + rpt('-', 75) + "+" + RESET));
        System.out.println(UIHelper.centerLine(borderColor + "|" + RESET
                + padBoth("\uD83C\uDF7F CINEMA FOOD COUNTER \uD83C\uDF7F", 75) + borderColor + "|" + RESET));
        System.out.println(UIHelper.centerLine(borderColor + "+" + rpt('-', 75) + "+" + RESET));
        System.out.println();

        String currentCategory = "";
        for (int i = 0; i < menu.size(); i++) {
            FoodItem item = menu.get(i);

            // Print category header when category changes
            if (!item.category().equals(currentCategory)) {
                currentCategory = item.category();
                System.out.println();
                System.out.println(
                        UIHelper.centerLine(PINK + BOLD + "  ── " + currentCategory + " ──" + RESET));
            }

            String line = String.format("  [%2d]  %s %-35s %-8s %sRs.%-4d%s", i + 1, item.emoji(),
                    item.name(), "(" + item.size() + ")", GREEN, item.price(), RESET);
            System.out.println(UIHelper.centerLine(line));
        }
        System.out.println();
        System.out.println(
                UIHelper.centerLine("  [" + (menu.size() + 1) + "]  " + RED + "DONE ORDERING" + RESET));

        if (!isEmpty()) {
            System.out.println();
            System.out.println(UIHelper
                    .centerLine(YELLOW + "  CART: " + cart.values().stream().mapToInt(Integer::intValue).sum()
                            + " items | Rs." + (int) getTotal() + RESET));
        }
    }

    public void interactiveOrder() {
        while (true) {
            UIHelper.clearScreen();
            displayMenu();
            int choice = UIHelper.getIntInput("Select item", 1, menu.size() + 1);
            if (choice == menu.size() + 1)
                return;

            int qty = UIHelper.getIntInput("Quantity", 1, 99);
            FoodItem item = menu.get(choice - 1);
            cart.merge(item, qty, Integer::sum);
            UIHelper.showSuccess("Added " + qty + "x " + item.name() + " (" + item.size() + ")");
        }
    }

    private static String rpt(char c, int t) {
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

    private record FoodItem(String name, int price, String size, String emoji, String category) {
    }
}
