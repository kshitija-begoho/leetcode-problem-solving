package interviewpractice;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manage an initially empty bank. Account IDs are nonempty, case-sensitive strings. All amounts
 * are whole units. Balances, activity totals, and transfer deadlines fit in a long. Timestamps
 * are nonnegative milliseconds and arrive in nondecreasing order across calls. Calls at the
 * same timestamp take effect in call order. Failed requests make no changes of their own.
 *
 * <p>Level 1. {@code createAccount} creates an account with balance zero and returns true.
 * A duplicate ID returns false and preserves the account. {@code deposit} adds funds and
 * {@code pay} deducts funds. Each returns the new balance on success, or an empty optional
 * if the account is unknown or the amount is nonpositive. A payment also fails when funds
 * are insufficient. {@code balance} returns the available balance, or empty for an unknown ID.
 *
 * <p>Level 2. {@code topActivity} returns up to {@code limit} accounts formatted as
 * {@code id(total)}, where {@code total} is the sum of all successful deposit and payment
 * amounts for that account. A payment increases the activity total even though it reduces
 * the balance. Sort by activity descending, then account ID ascending. Include accounts
 * with zero activity if there is room. The limit is nonnegative.
 *
 * <p>Level 3. {@code transfer} holds funds from an existing source account for an existing,
 * distinct target account. Return an empty optional for an invalid account, a nonpositive
 * amount, or insufficient funds. Only successful requests use an ID, starting at
 * {@code transfer1}, followed by {@code transfer2}, and so on. Pending funds are already
 * deducted from the source's available balance. They do not reach the target or count toward
 * activity until accepted. {@code acceptTransfer} returns true only when the target accepts
 * a pending transfer. Credit the target and add the amount to each account's activity total.
 * Acceptance can happen only once. The source balance was already debited when the hold began.
 *
 * <p>Level 3 expiry. A pending transfer can be accepted through its request timestamp plus
 * 86,400,000 milliseconds (24 hours), inclusive. From the next millisecond onward it is
 * expired. Before each call, refund all expired pending transfers to their sources exactly
 * once. Refunds do not count toward activity. Expired transfers can never be accepted, and
 * accepted transfers do not expire. Expiry applies even when the current request fails or
 * only reads a balance or ranking.
 *
 * <p>Level 4. {@code mergeAccounts} absorbs one active account into another and returns true.
 * Return false if either account is unknown or the IDs are identical. Sum the available
 * balances and activity totals without adding activity for the merge. Retire the absorbed
 * account ID permanently so it cannot be used or created again. For every pending transfer,
 * replace any occurrence of the absorbed account ID with the surviving ID and keep the
 * original transfer ID and deadline. If both endpoints become the same account, cancel
 * the transfer immediately and refund its held funds to the survivor without adding activity.
 */
public class BankingSystem {
//* <p>Level 1. {@code createAccount} creates an account with balance zero and returns true.
//            * A duplicate ID returns false and preserves the account. {@code deposit} adds funds and
// * {@code pay} deducts funds. Each returns the new balance on success, or an empty optional
// * if the account is unknown or the amount is nonpositive. A payment also fails when funds
// * are insufficient. {@code balance} returns the available balance, or empty for an unknown ID.

    Map<String, Account> accounts = new HashMap<>();
    Set<String> transferIds = new LinkedHashSet<>();
    Map<String, Transfer> transfers = new ConcurrentHashMap<>();
    private static class Account
    {
        long balance;
        long transAmount;
        long timestamp;

        public long getTransAmount() {
            return transAmount;
        }
    }
    private static class Transfer
    {
        long timestamp;
        String sourceId;
        String targetId;
        long amount;
    }
    public boolean createAccount(long timestamp, String accountId) {
        expireTransfers(timestamp);
        Account account = new Account();
        account.timestamp = timestamp;
        Account existed = accounts.putIfAbsent(accountId,account);
        return existed == null;
    }



    public OptionalLong deposit(long timestamp, String accountId, long amount) {
        expireTransfers(timestamp);
        Account account = accounts.get(accountId);
       if(account == null || amount <= 0)
       {
           return OptionalLong.empty();
       }

       long newBalance = account.balance + amount;
       long newTransAmount = account.transAmount + amount;
       account.balance = newBalance;
       account.timestamp = timestamp;
       account.transAmount = newTransAmount;
       return OptionalLong.of(newBalance);
    }

    public OptionalLong pay(long timestamp, String accountId, long amount) {
        expireTransfers(timestamp);
        Account account = accounts.get(accountId);
        if(account == null || amount <= 0 || account.balance < amount)
        {
            return OptionalLong.empty();
        }
        long newBalance = account.balance - amount;
        long newTransAmount = account.transAmount + amount;
        account.balance = newBalance;
        account.timestamp = timestamp;
        account.transAmount = newTransAmount;
        return OptionalLong.of(newBalance);
    }

    public OptionalLong balance(long timestamp, String accountId) {
        expireTransfers(timestamp);
        Account account = accounts.get(accountId);
        if(account == null)
        {
            return OptionalLong.empty();
        }

        return OptionalLong.of(account.balance);
    }

//    private void checkExpiredReturnsMultipleTransfers(Account account, long timestamp, String accountId) {
//        for(Map.Entry<String,Transfer> trans: transfers.entrySet())
//        {
//            Transfer transfer = trans.getValue();
//            if(transfer.sourceId.equals(accountId))
//            {
//                if(checkIfExpiredAndRefund(account, transfer.amount, timestamp,transfer.timestamp))
//                {
//                    transfers.remove(trans.getKey());
//                   // transferIds.remove(trans.getKey());
//                }
//            }
//        }
//    }


    //    * <p>Level 2. {@code topActivity} returns up to {@code limit} accounts formatted as
// * {@code id(total)}, where {@code total} is the sum of all successful deposit and payment
// * amounts for that account. A payment increases the activity total even though it reduces
// * the balance. Sort by activity descending, then account ID ascending. Include accounts
// * with zero activity if there is room. The limit is nonnegative.
    public List<String> topActivity(long timestamp, int limit) {
        expireTransfers(timestamp);
       Comparator<Account> byTransAmt = Comparator.comparingLong(Account::getTransAmount);
       Comparator<Map.Entry<String,Account>> byTransAmt2 = Map.Entry.comparingByValue(byTransAmt);
        Comparator<Map.Entry<String,Account>> byTransAmt2Rev = byTransAmt2.reversed();
        Comparator<Map.Entry<String,Account>> byKey = Map.Entry.comparingByKey();
        Comparator<Map.Entry<String,Account>> finalOrder = byTransAmt2Rev.thenComparing(byKey);
        return accounts.entrySet().stream().sorted(finalOrder).limit(limit).map(entry -> entry.getKey()+"("+entry.getValue().getTransAmount()+")").toList();
    }


//    * <p>Level 3. {@code transfer} holds funds from an existing source account for an existing,
// * distinct target account. Return an empty optional for an invalid account, a nonpositive
// * amount, or insufficient funds. Only successful requests use an ID, starting at
// * {@code transfer1}, followed by {@code transfer2}, and so on. Pending funds are already
// * deducted from the source's available balance. They do not reach the target or count toward
//            * activity until accepted. {@code acceptTransfer} returns true only when the target accepts
// * a pending transfer. Credit the target and add the amount to each account's activity total.
//            * Acceptance can happen only once. The source balance was already debited when the hold began.
//    * <p>Level 3 expiry. A pending transfer can be accepted through its request timestamp plus
// * 86,400,000 milliseconds (24 hours), inclusive. From the next millisecond onward it is
// * expired. Before each call, refund all expired pending transfers to their sources exactly
// * once. Refunds do not count toward activity. Expired transfers can never be accepted, and
// * accepted transfers do not expire. Expiry applies even when the current request fails or
// * only reads a balance or ranking.
    public Optional<String> transfer(long timestamp, String sourceId, String targetId, long amount) {
        //deduct from source account
        expireTransfers(timestamp);
        Account account = accounts.get(sourceId);
        if(account == null || amount <= 0  || !accounts.containsKey(targetId) || sourceId.equals(targetId))
        {
            return Optional.empty(); //remember dynamic nature of this
        }

        if(account.balance < amount)
        {
            return Optional.empty();
        }
        Transfer transfer = new Transfer();
        transfer.sourceId = sourceId;
        transfer.targetId = targetId;
        transfer.amount = amount;
        transfer.timestamp = timestamp;
        String transferId = getNewTranId();
        transferIds.add(transferId);
        transfers.put(transferId,transfer);
        account.balance = account.balance - amount;
        account.timestamp = timestamp;
        return Optional.of(transferId);
    }

    //helper method
    private String getNewTranId() {
        String prefix = "transfer";
        StringBuilder digits = new StringBuilder();
        int transNumber = 1;
        //fetch digits from existing
        if(!transferIds.isEmpty())
        {
            String latest = transferIds.stream().skip(transferIds.size() - 1).findFirst().orElse("");
            for(char c: latest.toCharArray())
            {
                if(Character.isDigit(c))
                {
                    digits.append(c);
                }
            }
            transNumber = Integer.parseInt(digits.toString()) + 1;
        }
        return prefix+transNumber;

    }



    //{@code acceptTransfer} returns true only when the target accepts
    // * a pending transfer. Credit the target and add the amount to each account's activity total.
//            * Acceptance can happen only once. The source balance was already debited when the hold began.
//    * <p>Level 3 expiry. A pending transfer can be accepted through its request timestamp plus
// * 86,400,000 milliseconds (24 hours), inclusive. From the next millisecond onward it is
// * expired. Before each call, refund all expired pending transfers to their sources exactly
// * once. Refunds do not count toward activity. Expired transfers can never be accepted, and
// * accepted transfers do not expire. Expiry applies even when the current request fails or
// * only reads a balance or ranking.
    public boolean acceptTransfer(long timestamp, String accountId, String transferId) {
        expireTransfers(timestamp);
       Transfer transfer = transfers.get(transferId);
       boolean isTransactionSuccess = false;
       if(transfer == null)
       {
           return false;
       }
       if(!transfer.targetId.equals(accountId))
        {
           return false;
        }
       Account account = accounts.get(transfer.sourceId);

//       if(timestamp >=  transfer.timestamp && timestamp <= transfer.timestamp + 86400000)
//        {
            if(deposit(timestamp,accountId,transfer.amount).isPresent())
            {

                account.transAmount = account.transAmount + transfer.amount;
                isTransactionSuccess = true;
            }
      //  }
        transfers.remove(transferId);
        //transferIds.remove(transferId);
       return isTransactionSuccess;
    }

   private void expireTransfers(long currentTime)
    {
for(Map.Entry<String,Transfer> entry: transfers.entrySet())
{
    long transTime = entry.getValue().timestamp;
    String sourceId = entry.getValue().sourceId;
    long amount = entry.getValue().amount;
    if(!(currentTime >= transTime  && currentTime <= transTime + 86400000))
    {
        Account account = accounts.get(sourceId);
        account.balance = account.balance + amount;
        transfers.remove(entry.getKey());
    }


}
    }

//    private boolean checkIfExpiredAndRefund(Account account, long amount, long currentTime, long transTime) {
//        if(!(currentTime >=  transTime && currentTime <= transTime + 86400000))
//        {
//            refund(account,amount,currentTime);
//            return true;
//        }
//        return false;
//    }

    //helper
//    private void refund(Account account, long amount, long timestamp)
//    {
//        account.balance = account.balance + amount;
//        account.timestamp = timestamp;
//    }

    public boolean mergeAccounts(long timestamp, String survivingId, String absorbedId) {
        throw new UnsupportedOperationException();
    }
}
