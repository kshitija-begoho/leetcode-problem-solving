package interviewpractice;

import java.util.*;

/**
 * Track balances in whole cents. Amounts, their negations, and sums fit in a long. Timestamps
 * may arrive out of order. Mutating methods return true on success. Failed operations leave
 * the ledger unchanged and do not consume transaction IDs.
 *
 * <p>Level 1. {@code addEmployee} creates a zero balance and returns false for a duplicate ID.
 * {@code record} posts a signed, nonzero adjustment for an existing employee and returns false
 * for an unknown employee, zero adjustment, or previously used transaction ID. A balance may
 * be negative. {@code balance} returns an empty optional for an unknown employee.
 *
 * <p>Level 2. {@code totalBetween} sums an employee's postings with timestamps in [from, to).
 * Return zero for an unknown employee or when {@code from >= to}.
 *
 * <p>Level 3. {@code transfer} moves a positive amount between distinct existing employees.
 * It succeeds only if the source's current balance covers the amount and the transaction ID
 * is unused. Both postings share the supplied timestamp and transaction ID.
 *
 * <p>Level 4. {@code reverse} uses a fresh transaction ID and posts the opposite of each
 * original posting at the new timestamp. The target must be an existing adjustment or transfer
 * that has not been reversed, and the reversal timestamp must be at least the original timestamp.
 * Reversals can cause negative balances. A reversal cannot itself be reversed.
 */
public class PayrollLedger {


//    <p>Level 1. {@code addEmployee} creates a zero balance and returns false for a duplicate ID.
// * {@code record} posts a signed, nonzero adjustment for an existing employee and returns false
//            * for an unknown employee, zero adjustment, or previously used transaction ID. A balance may
// * be negative. {@code balance} returns an empty optional for an unknown employee.

    Map<String, Payroll> empPayrolls = new HashMap<>();
    Set<String> transactionIds = new HashSet<>();
    static class Payroll
    {
        List<Transaction> transactions = new ArrayList<>();
        long balance;
    }
    static class Transaction
    {
        String transactionId;
        long timestamp;
        long cents;
    }
    public boolean addEmployee(String employeeId) {
        Payroll payroll = empPayrolls.putIfAbsent(employeeId, new Payroll());
        return payroll == null;
    }

    public boolean record(String transactionId, String employeeId, long cents, long timestamp) {
        Payroll payroll = empPayrolls.get(employeeId);
        if(payroll == null || cents == 0 || transactionIds.contains(transactionId))
        {
            return false;
        }
        payroll.balance = payroll.balance + cents;
        Transaction transaction = new Transaction();
        transaction.transactionId = transactionId;
        transaction.timestamp = timestamp;
        transaction.cents = cents;
        payroll.transactions.add(transaction);
        transactionIds.add(transactionId);
        return true;
    }

    public OptionalLong balance(String employeeId) {
        Payroll payroll = empPayrolls.get(employeeId);
        if(payroll == null)
        {
    return OptionalLong.empty();
        }
        return OptionalLong.of(payroll.balance);
    }

//     * <p>Level 2. {@code totalBetween} sums an employee's postings with timestamps in [from, to).
//            * Return zero for an unknown employee or when {@code from >= to}.
    public long totalBetween(String employeeId, long from, long to) {

        long totalBetween = 0;
        Payroll payroll = empPayrolls.get(employeeId);
        if(payroll == null)
        {
            return totalBetween;
        }
        for(Transaction transaction : payroll.transactions)
        {
            if(from <= transaction.timestamp && to > transaction.timestamp)
            {
                totalBetween += transaction.cents;
            }
        }
        return totalBetween;
    }

//     * <p>Level 3. {@code transfer} moves a positive amount between distinct existing employees.
//            * It succeeds only if the source's current balance covers the amount and the transaction ID
//            * is unused. Both postings share the supplied timestamp and transaction ID.
    // assertTrue(ledger.transfer("txn2", "ana", "bo", 100, 20));
    public boolean transfer(String transactionId, String sourceId, String targetId, long cents, long timestamp) {
        if(sourceId.equals(targetId) || !empPayrolls.containsKey(sourceId) || !empPayrolls.containsKey(targetId) || cents <= 0 || transactionIds.contains(transactionId))
        {
            return false;
        }
        Payroll srcPayroll = empPayrolls.get(sourceId);
        Payroll targetPayroll = empPayrolls.get(targetId);
        if(srcPayroll.balance < cents)
        {
            return false;
        }
        transactionIds.add(transactionId);
        srcPayroll.balance = srcPayroll.balance - cents;
        Transaction srcTransaction = new Transaction();
        srcTransaction.transactionId = transactionId;
        srcTransaction.timestamp = timestamp;
        srcTransaction.cents = -cents;

        Transaction targetTransaction = new Transaction();
        targetTransaction.transactionId = transactionId;
        targetTransaction.timestamp = timestamp;
        targetTransaction.cents = cents;

        targetPayroll.balance = targetPayroll.balance + cents;
        srcPayroll.transactions.add(srcTransaction);
        targetPayroll.transactions.add(targetTransaction);
        return true;

    }

    public boolean reverse(String reversalId, String transactionId, long timestamp) {
        throw new UnsupportedOperationException();
    }
}
