import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EqualSplitStrategy implements SplitStrategy {

    @Override
    public Map<User, Double> split(double totalAmount, List<User> participants, List<Double> values) {
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("At least one participant is required.");
        }

        Map<User, Double> splits = new LinkedHashMap<>();
        double share = totalAmount / participants.size();

        for (User user : participants) {
            splits.put(user, share);
        }

        return splits;
    }
}
