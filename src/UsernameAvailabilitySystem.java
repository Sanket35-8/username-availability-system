import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameAvailabilitySystem {

    // username -> userId
    private final ConcurrentHashMap<String, Integer> userMap;

    // username -> attempt count
    private final ConcurrentHashMap<String, AtomicInteger> attemptFrequency;

    public UsernameAvailabilitySystem() {
        userMap = new ConcurrentHashMap<>();
        attemptFrequency = new ConcurrentHashMap<>();
    }

    // Register a username
    public boolean registerUser(String username, int userId) {
        if (userMap.putIfAbsent(username.toLowerCase(), userId) == null) {
            return true;
        }
        return false;
    }

    // O(1) Availability Check
    public boolean checkAvailability(String username) {
        username = username.toLowerCase();

        // Track attempt frequency
        attemptFrequency
                .computeIfAbsent(username, k -> new AtomicInteger(0))
                .incrementAndGet();

        return !userMap.containsKey(username);
    }

    // Suggest alternatives
    public List<String> suggestAlternatives(String username) {
        username = username.toLowerCase();
        List<String> suggestions = new ArrayList<>();

        // Strategy 1: Append numbers
        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;
            if (!userMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        // Strategy 2: Replace "_" with "."
        if (username.contains("_")) {
            String dotVersion = username.replace("_", ".");
            if (!userMap.containsKey(dotVersion)) {
                suggestions.add(dotVersion);
            }
        }

        // Strategy 3: Add random 3-digit number
        String randomVersion = username + new Random().nextInt(999);
        if (!userMap.containsKey(randomVersion)) {
            suggestions.add(randomVersion);
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {
        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, AtomicInteger> entry : attemptFrequency.entrySet()) {
            int count = entry.getValue().get();
            if (count > max) {
                max = count;
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + max + " attempts)";
    }

    // ------------------ MAIN METHOD ------------------

    public static void main(String[] args) {

        UsernameAvailabilitySystem system = new UsernameAvailabilitySystem();

        // Preload some existing users
        system.registerUser("john_doe", 1);
        system.registerUser("admin", 2);
        system.registerUser("elonmusk", 3);

        // Sample Checks
        System.out.println("john_doe available? "
                + system.checkAvailability("john_doe"));

        System.out.println("jane_smith available? "
                + system.checkAvailability("jane_smith"));

        // Suggestions
        System.out.println("Suggestions for john_doe: "
                + system.suggestAlternatives("john_doe"));

        // Simulate multiple attempts
        for (int i = 0; i < 10543; i++) {
            system.checkAvailability("admin");
        }

        System.out.println("Most attempted username: "
                + system.getMostAttempted());
    }
}
