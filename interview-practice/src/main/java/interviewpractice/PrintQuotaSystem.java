package interviewpractice;

import java.util.*;

/**
 * Manage print queues and their page quotas. The system starts empty. IDs are nonempty,
 * case-sensitive strings. Timestamps are nonnegative milliseconds and are nondecreasing across
 * calls. Calls at the same timestamp take effect in call order. Page totals and due times fit in
 * a long. Failed requests make no changes of their own.
 *
 * <p>Level 1. {@code createQueue} creates a queue with zero available pages and returns true.
 * A duplicate ID returns false and preserves the existing queue. {@code grantPages} adds to the
 * available quota. {@code printNow} deducts the pages printed from the available quota. Each
 * returns the new available quota, or an empty optional for an unknown queue or nonpositive page
 * count. Printing also fails if the available quota is insufficient. {@code remainingPages}
 * returns the available quota, or an empty optional for an unknown queue.
 *
 * <p>Level 2. {@code topQueues} returns up to {@code limit} active queues as
 * {@code id(printedPages)}, including queues with zero printed pages. Order by total pages
 * printed descending, then by queue ID in ascending lexicographic order. Only successful print
 * operations contribute to the total. Grants do not count. The limit is nonnegative.
 *
 * <p>Level 3. {@code schedulePrint} reserves the requested pages immediately and schedules the
 * job to print at {@code timestamp + delay}. Return an empty optional for an unknown queue,
 * nonpositive page count, nonpositive delay, or insufficient available quota. Successful jobs
 * receive IDs {@code job1}, {@code job2}, and so on. Before handling every call, including queries
 * and failed requests, complete all pending jobs whose due time is at or before the call timestamp.
 * Completion adds the job's pages to its queue's printed total. The quota was already deducted
 * at scheduling. {@code cancelPrint} succeeds only for a still-pending job owned by the given
 * queue. It cancels the job and restores its reserved quota, without increasing printed totals.
 *
 * <p>Level 4. {@code mergeQueues} absorbs one active queue into another. Return false if either
 * queue is inactive or the IDs are the same. On success, add the absorbed queue's available quota
 * and printed total to the survivor. Move all its jobs, including completed and canceled jobs, to
 * the survivor without changing their IDs, due times, or states. Retire the absorbed queue ID
 * permanently. {@code jobStatus} returns {@code "PENDING"}, {@code "COMPLETED"}, or
 * {@code "CANCELED"} for a job owned by the supplied active queue ID, or an empty optional
 * otherwise. Due jobs complete before a merge or status query is processed.
 */
public class PrintQuotaSystem {


//    * <p>Level 1. {@code createQueue} creates a queue with zero available pages and returns true.
//            * A duplicate ID returns false and preserves the existing queue. {@code grantPages} adds to the
// * available quota. {@code printNow} deducts the pages printed from the available quota. Each
// * returns the new available quota, or an empty optional for an unknown queue or nonpositive page
// * count. Printing also fails if the available quota is insufficient. {@code remainingPages}
// * returns the available quota, or an empty optional for an unknown queue.

    Map<String, Print> prints = new HashMap<>();
    static class Print
    {
        long timestamp;
        long pages;
        long printedPages;

        public long getPrintedPages()
        {
            return printedPages;
        }
    }

    //creates a queue with zero available pages and returns true.
    //            * A duplicate ID returns false and preserves the existing queue.
    public boolean createQueue(long timestamp, String queueId) {
        Print print = new Print();
       return prints.putIfAbsent(queueId,print) == null;
    }

  //  {@code grantPages} adds to the
    // * available quota.
    public OptionalLong grantPages(long timestamp, String queueId, long pages) {
        Print print = prints.get(queueId);
        if(print == null || pages <= 0)
        {
            return OptionalLong.empty();
        }
        long newPages = print.pages + pages;
        print.pages = newPages;
        return OptionalLong.of(newPages);
    }

    //{@code printNow} deducts the pages printed from the available quota
    public OptionalLong printNow(long timestamp, String queueId, long pages) {
        Print print = prints.get(queueId);
        if(print == null || pages <= 0 ||  print.pages < pages)
        {
            return OptionalLong.empty();
        }
        long newPages = print.pages - pages;
        long newPrintedPages = print.printedPages + pages;
        print.pages = newPages;
        print.printedPages = newPrintedPages;
        return OptionalLong.of(newPages);
    }

   // {@code remainingPages}
    // * returns the available quota, or an empty optional for an unknown queue.
    public OptionalLong remainingPages(long timestamp, String queueId) {
        Print print = prints.get(queueId);
        if(print == null)
        {
            return OptionalLong.empty();
        }
        return OptionalLong.of(print.pages);

    }

//    <p>Level 2. {@code topQueues} returns up to {@code limit} active queues as
// * {@code id(printedPages)}, including queues with zero printed pages. Order by total pages
// * printed descending, then by queue ID in ascending lexicographic order. Only successful print
// * operations contribute to the total. Grants do not count. The limit is nonnegative.
    public List<String> topQueues(long timestamp, int limit) {
        Comparator<Print> printedAsc = Comparator.comparingLong(Print::getPrintedPages);
        Comparator<Map.Entry<String,Print>> printedAscMap = Map.Entry.comparingByValue(printedAsc);
        Comparator<Map.Entry<String,Print>> printedDescMap = printedAscMap.reversed();
        Comparator<Map.Entry<String,Print>> queueIdAsc =  Map.Entry.comparingByKey();
        Comparator<Map.Entry<String,Print>> finalOrder = printedDescMap.thenComparing(queueIdAsc);
        return prints.entrySet().stream().sorted(finalOrder).limit(limit).map(entry -> entry.getKey()+"("+entry.getValue().getPrintedPages()+")").toList();
    }

    public Optional<String> schedulePrint(long timestamp, String queueId, long pages, long delay) {
        throw new UnsupportedOperationException();
    }

    public boolean cancelPrint(long timestamp, String queueId, String jobId) {
        throw new UnsupportedOperationException();
    }

    public boolean mergeQueues(long timestamp, String survivingId, String absorbedId) {
        throw new UnsupportedOperationException();
    }

    public Optional<String> jobStatus(long timestamp, String queueId, String jobId) {
        throw new UnsupportedOperationException();
    }
}
