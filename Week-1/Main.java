import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Register all available split strategies (no if/else needed!)
        Map<String, SplitStrategy> strategies = new HashMap<>();
        strategies.put("EQUAL", new EqualSplitStrategy());
        strategies.put("EXACT", new ExactSplitStrategy());
        strategies.put("PERCENTAGE", new PercentageSplitStrategy());

        ExpenseManager manager = new ExpenseManager();
        Map<String, User> usersByName = new LinkedHashMap<>();
        List<User> allUsers = new ArrayList<>();

        System.out.print("How many users? ");
        int numUsers = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 1; i <= numUsers; i++) {
            System.out.print("Enter name of user " + i + ": ");
            String name = scanner.nextLine().trim();
            User user = new User(name);
            usersByName.put(name.toLowerCase(), user);
            allUsers.add(user);
            manager.addUser(user);
        }

        System.out.print("\nHow many expenses do you want to add? ");
        int numExpenses = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 1; i <= numExpenses; i++) {
            System.out.println("\n--- Expense " + i + " ---");

            System.out.print("Description: ");
            String description = scanner.nextLine().trim();

            System.out.print("Paid by (name): ");
            String payerName = scanner.nextLine().trim().toLowerCase();
            User paidBy = usersByName.get(payerName);
            if (paidBy == null) {
                System.out.println("User not found. Skipping this expense.");
                continue;
            }

            System.out.print("Total amount: ");
            double totalAmount = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Split type (EQUAL / EXACT / PERCENTAGE): ");
            String splitType = scanner.nextLine().trim().toUpperCase();
            SplitStrategy strategy = strategies.get(splitType);
            if (strategy == null) {
                System.out.println("Invalid split type. Skipping this expense.");
                continue;
            }

            System.out.print("Enter values for each user separated by space (leave blank for EQUAL): ");
            String valuesLine = scanner.nextLine().trim();
            List<Double> values = new ArrayList<>();
            if (!valuesLine.isEmpty()) {
                String[] parts = valuesLine.split("\\s+");
                for (String part : parts) {
                    values.add(Double.parseDouble(part));
                }
            }

            try {
                Expense expense = new Expense(
                        description,
                        paidBy,
                        totalAmount,
                        allUsers,
                        values,
                        strategy
                );
                manager.addExpense(expense);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        manager.showNetBalances();
        scanner.close();
    }
}
