import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PercentageSplitStrategy implements SplitStrategy {

    @Override
    public Map<User, Double> split(double totalAmount, List<User> participants, List<Double> values) {
        if (participants == null || values == null || participants.size() != values.size()) {
            throw new IllegalArgumentException("Participants and percentages must have the same size.");
        }

        double totalPercent = 0;
        for (double percent : values) {
            totalPercent += percent;
        }

        if (Math.abs(totalPercent - 100.0) > 0.01) {
            throw new IllegalArgumentException("Percentages must add up to 100.");
        }

        Map<User, Double> splits = new LinkedHashMap<>();
        for (int i = 0; i < participants.size(); i++) {
            double share = (totalAmount * values.get(i)) / 100.0;
            splits.put(participants.get(i), share);
        }

        return splits;
    }
}
