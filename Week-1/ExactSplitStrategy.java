import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExactSplitStrategy implements SplitStrategy {

    @Override
    public Map<User, Double> split(double totalAmount, List<User> participants, List<Double> values) {
        if (participants == null || values == null || participants.size() != values.size()) {
            throw new IllegalArgumentException("Participants and exact amounts must have the same size.");
        }

        double sum = 0;
        for (double amount : values) {
            sum += amount;
        }

        if (Math.abs(sum - totalAmount) > 0.01) {
            throw new IllegalArgumentException("Exact amounts must add up to the total amount.");
        }

        Map<User, Double> splits = new LinkedHashMap<>();
        for (int i = 0; i < participants.size(); i++) {
            splits.put(participants.get(i), values.get(i));
        }

        return splits;
    }
}
