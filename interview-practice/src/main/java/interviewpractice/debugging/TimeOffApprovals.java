package interviewpractice.debugging;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Debugging exercise. Track time-off requests and remaining hours. The constructor takes
 * starting balances for known employees. All amounts are whole hours and fit in an int.
 *
 * <p>{@code submit} opens a pending request without deducting hours. The employee must exist,
 * the request ID must be unused, and the requested number of hours must be positive.
 * {@code approve} succeeds only for a pending request with enough remaining hours. It deducts
 * the requested hours exactly once. {@code cancel} closes a pending or approved request.
 * Canceling an approved request restores the deducted hours exactly once. Canceling a pending
 * request leaves the balance unchanged. Failed operations leave requests and balances unchanged.
 *
 * <p>{@code remainingHours} and {@code status} return empty optionals for unknown IDs.
 */
public class TimeOffApprovals {

    private final Map<String, Integer> balances;
    private final Map<String, Request> requests = new HashMap<>();

    public TimeOffApprovals(Map<String, Integer> startingHours) {
        balances = new HashMap<>(startingHours);
    }

    public boolean submit(String requestId, String employeeId, int hours) {
        if (!balances.containsKey(employeeId) || requests.containsKey(requestId) || hours <= 0) {
            return false;
        }
        requests.put(requestId, new Request(employeeId, hours, Status.PENDING));
        return true;
    }

    public boolean approve(String requestId) {
        Request request = requests.get(requestId);
        //if (request == null || request.status() == Status.CANCELED) {
        if (request == null || request.status() == Status.CANCELED || request.status() == Status.APPROVED) {
            return false;
        }

        int available = balances.get(request.employeeId());
        if (available < request.hours()) {
            return false;
        }

        balances.put(request.employeeId(), available - request.hours());
        requests.put(requestId, new Request(request.employeeId(), request.hours(), Status.APPROVED));
        return true;
    }

    public boolean cancel(String requestId) {
        Request request = requests.get(requestId);
        if (request == null || request.status() == Status.CANCELED) {
            return false;
        }

        if(request.status() != Status.PENDING) {
            balances.merge(request.employeeId(), request.hours(), Integer::sum);
        }
        requests.put(requestId, new Request(request.employeeId(), request.hours(), Status.CANCELED));
        return true;
    }

    public OptionalInt remainingHours(String employeeId) {
        Integer balance = balances.get(employeeId);
        return balance == null ? OptionalInt.empty() : OptionalInt.of(balance);
    }

    public Optional<Status> status(String requestId) {
        return Optional.ofNullable(requests.get(requestId)).map(Request::status);
    }

    public enum Status {
        PENDING, APPROVED, CANCELED
    }

    private record Request(String employeeId, int hours, Status status) {
    }
}
