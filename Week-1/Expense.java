import java.util.List;
import java.util.Map;

public class Expense {
    private String description;
    private User paidBy;
    private double totalAmount;
    private List<User> participants;
    private List<Double> values;
    private SplitStrategy splitStrategy;

    public Expense(
            String description,
            User paidBy,
            double totalAmount,
            List<User> participants,
            List<Double> values,
            SplitStrategy splitStrategy) {
        this.description = description;
        this.paidBy = paidBy;
        this.totalAmount = totalAmount;
        this.participants = participants;
        this.values = values;
        this.splitStrategy = splitStrategy;
    }

    public Map<User, Double> calculateSplits() {
        return splitStrategy.split(totalAmount, participants, values);
    }

    public String getDescription() {
        return description;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
