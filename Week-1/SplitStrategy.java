import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public interface SplitStrategy {
    Map<String, Double> split(double totalAmount, List<String> users, List<Double> values);
}

class EqualSplit implements SplitStrategy {
    @Override
    public Map<String, Double> split(double totalAmount, List<String> users, List<Double> values) {
        Map<String, Double> splits = new LinkedHashMap<>();
        double share = totalAmount / users.size();
        for (String user : users) {
            splits.put(user, share);
        }
        return splits;
    }
}

class ExactSplit implements SplitStrategy {
    @Override
    public Map<String, Double> split(double totalAmount, List<String> users, List<Double> values) {
        if (values.size() != users.size()) {
            throw new IllegalArgumentException("Enter one exact amount for each user.");
        }

        double sum = 0;
        for (double amount : values) {
            sum += amount;
        }
        if (Math.abs(sum - totalAmount) > 0.01) {
            throw new IllegalArgumentException("Exact amounts must add up to " + totalAmount);
        }

        Map<String, Double> splits = new LinkedHashMap<>();
        for (int i = 0; i < users.size(); i++) {
            splits.put(users.get(i), values.get(i));
        }
        return splits;
    }
}

class PercentageSplit implements SplitStrategy {
    @Override
    public Map<String, Double> split(double totalAmount, List<String> users, List<Double> values) {
        if (values.size() != users.size()) {
            throw new IllegalArgumentException("Enter one percentage for each user.");
        }

        double totalPercent = 0;
        for (double percent : values) {
            totalPercent += percent;
        }
        if (Math.abs(totalPercent - 100.0) > 0.01) {
            throw new IllegalArgumentException("Percentages must add up to 100.");
        }

        Map<String, Double> splits = new LinkedHashMap<>();
        for (int i = 0; i < users.size(); i++) {
            double share = (totalAmount * values.get(i)) / 100.0;
            splits.put(users.get(i), share);
        }
        return splits;
    }
}
