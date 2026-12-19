import java.util.LinkedHashMap;
import java.util.Map;

public class ExpenseManager {
    private Map<User, Double> balances = new LinkedHashMap<>();

    public void addUser(User user) {
        balances.put(user, 0.0);
    }

    public void addExpense(Expense expense) {
        Map<User, Double> splits = expense.calculateSplits();
        User paidBy = expense.getPaidBy();

        System.out.println("\nExpense: " + expense.getDescription()
                + " (Total: " + String.format("%.2f", expense.getTotalAmount())
                + ", Paid by: " + paidBy.getName() + ")");

        // The person who paid is owed the full amount initially
        balances.put(paidBy, balances.get(paidBy) + expense.getTotalAmount());

        // Each participant owes their share
        for (Map.Entry<User, Double> entry : splits.entrySet()) {
            User user = entry.getKey();
            double share = entry.getValue();

            balances.put(user, balances.get(user) - share);
            System.out.println("  " + user.getName() + " owes " + String.format("%.2f", share));
        }
    }

    public void showNetBalances() {
        System.out.println("\n--- Net Balances ---");
        for (Map.Entry<User, Double> entry : balances.entrySet()) {
            String name = entry.getKey().getName();
            double balance = entry.getValue();

            if (balance > 0.01) {
                System.out.println(name + " gets back " + String.format("%.2f", balance));
            } else if (balance < -0.01) {
                System.out.println(name + " owes " + String.format("%.2f", Math.abs(balance)));
            } else {
                System.out.println(name + " is settled up");
            }
        }
    }
}
