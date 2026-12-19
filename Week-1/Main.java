import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, SplitStrategy> strategies = new HashMap<>();
        strategies.put("EQUAL", new EqualSplit());
        strategies.put("EXACT", new ExactSplit());
        strategies.put("PERCENTAGE", new PercentageSplit());

        ExpenseManager manager = new ExpenseManager();
        List<String> users = new ArrayList<>();

        System.out.print("How many users? ");
        int numUsers = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 1; i <= numUsers; i++) {
            System.out.print("Enter name of user " + i + ": ");
            String name = scanner.nextLine().trim();
            users.add(name);
            manager.addUser(name);
        }

        System.out.print("\nHow many expenses? ");
        int numExpenses = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 1; i <= numExpenses; i++) {
            System.out.println("\n--- Expense " + i + " ---");

            System.out.print("Description: ");
            String description = scanner.nextLine().trim();

            System.out.print("Paid by: ");
            String paidBy = scanner.nextLine().trim();
            if (!manager.hasUser(paidBy)) {
                System.out.println("User not found. Skipping.");
                continue;
            }

            System.out.print("Total amount: ");
            double totalAmount = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Split type (EQUAL / EXACT / PERCENTAGE): ");
            String type = scanner.nextLine().trim().toUpperCase();
            SplitStrategy strategy = strategies.get(type);
            if (strategy == null) {
                System.out.println("Invalid split type. Skipping.");
                continue;
            }

            System.out.print("Enter values separated by space (leave blank for EQUAL): ");
            String line = scanner.nextLine().trim();
            List<Double> values = new ArrayList<>();
            if (!line.isEmpty()) {
                for (String part : line.split("\\s+")) {
                    values.add(Double.parseDouble(part));
                }
            }

            try {
                manager.addExpense(description, paidBy, totalAmount, users, values, strategy);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        manager.showBalances();
        scanner.close();
    }
}
