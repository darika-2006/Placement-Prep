import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpenseManager {
    private Map<String, Double> balances = new LinkedHashMap<>();

    public void addUser(String name) {
        balances.put(name, 0.0);
    }

    public boolean hasUser(String name) {
        return balances.containsKey(name);
    }

    public void addExpense(
            String description,
            String paidBy,
            double totalAmount,
            List<String> users,
            List<Double> values,
            SplitStrategy strategy) {

        Map<String, Double> splits = strategy.split(totalAmount, users, values);

        System.out.println("\nExpense: " + description
                + " (Total: " + String.format("%.2f", totalAmount)
                + ", Paid by: " + paidBy + ")");

        balances.put(paidBy, balances.get(paidBy) + totalAmount);

        for (Map.Entry<String, Double> entry : splits.entrySet()) {
            String user = entry.getKey();
            double share = entry.getValue();
            balances.put(user, balances.get(user) - share);
            System.out.println("  " + user + " owes " + String.format("%.2f", share));
        }
    }

    public void showBalances() {
        System.out.println("\n--- Net Balances ---");
        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            String name = entry.getKey();
            double amount = entry.getValue();

            if (amount > 0.01) {
                System.out.println(name + " gets back " + String.format("%.2f", amount));
            } else if (amount < -0.01) {
                System.out.println(name + " owes " + String.format("%.2f", Math.abs(amount)));
            } else {
                System.out.println(name + " is settled up");
            }
        }
    }
}
