import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        User alice = new User("Alice");
        User bob = new User("Bob");
        User charlie = new User("Charlie");

        ExpenseManager manager = new ExpenseManager();
        manager.addUser(alice);
        manager.addUser(bob);
        manager.addUser(charlie);

        List<User> allUsers = Arrays.asList(alice, bob, charlie);

        // 1. EQUAL split: Dinner of 300 paid by Alice
        Expense dinner = new Expense(
                "Dinner",
                alice,
                300.0,
                allUsers,
                Collections.emptyList(),
                new EqualSplitStrategy()
        );
        manager.addExpense(dinner);

        // 2. EXACT split: Groceries of 250 paid by Bob (Alice: 100, Bob: 50, Charlie: 100)
        Expense groceries = new Expense(
                "Groceries",
                bob,
                250.0,
                allUsers,
                Arrays.asList(100.0, 50.0, 100.0),
                new ExactSplitStrategy()
        );
        manager.addExpense(groceries);

        // 3. PERCENTAGE split: Cab of 200 paid by Charlie (Alice: 50%, Bob: 25%, Charlie: 25%)
        Expense cab = new Expense(
                "Cab Ride",
                charlie,
                200.0,
                allUsers,
                Arrays.asList(50.0, 25.0, 25.0),
                new PercentageSplitStrategy()
        );
        manager.addExpense(cab);

        manager.showNetBalances();
    }
}
