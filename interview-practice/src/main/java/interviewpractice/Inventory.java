package interviewpractice;

import java.util.*;

/**
 * Track available stock by SKU. Each inventory starts empty. Quantities are positive integers
 * and stock counts fit in an int.
 *
 * <p>Level 1. {@code add} increases available stock and returns the new count. {@code remove}
 * returns true only if it removes the requested quantity. If there is insufficient stock,
 * it returns false and changes nothing. An unknown SKU has zero available stock.
 *
 * <p>Level 2. {@code topAvailable} returns up to {@code limit} SKUs with positive stock,
 * ordered by available quantity descending, then by SKU ascending. The limit is nonnegative.
 *
 * <p>Level 3. {@code reserve} reduces available stock and associates the quantity and SKU with
 * a reservation ID. It returns false if that ID is active or if stock is insufficient.
 * {@code cancelReservation} returns true when it restores reserved stock and frees the ID
 * for reuse, or false for an inactive or unknown reservation. Failed operations leave stock
 * and reservations unchanged.
 */
public class Inventory {

    HashMap<String,Integer> stocks = new HashMap<>();
    HashMap<String, HashMap<String,Integer>> reservations = new HashMap<>();

    public int add(String sku, int quantity) {
        stocks.compute(sku,(key, value) -> value == null ? quantity : value + quantity);
        return stocks.get(sku);
    }

    public boolean remove(String sku, int quantity) {
       if(stocks.containsKey(sku))
       {
           int existingQuantity = stocks.get(sku);
           if(existingQuantity >= quantity)
           {
               if(existingQuantity == quantity)
               {
                   stocks.remove(sku);
               }
               else {
                   stocks.put(sku, existingQuantity - quantity);
               }
               return true;
           }
       }
       return false;
    }

    public int available(String sku) {
        if(stocks.containsKey(sku))
        {
            return stocks.get(sku);
        }
        return 0;
    }

    public List<String> topAvailable(int limit) {
        if(stocks.isEmpty())
        {
          return List.of();
        }
        int possibleLimit = Math.min(limit, stocks.size());
        return stocks.entrySet().stream().sorted(HashMap.Entry.<String,Integer>comparingByValue(Comparator.reverseOrder())
                .thenComparing(HashMap.Entry.comparingByKey())).limit(possibleLimit).map(Map.Entry::getKey).toList();
    }

    public boolean reserve(String reservationId, String sku, int quantity) {

        if(!reservations.containsKey(reservationId))
        {
            boolean isRemoved = remove(sku, quantity);
            if(isRemoved)
            {
                HashMap<String,Integer> order = new HashMap<>();
                order.put(sku,quantity);
                reservations.put(reservationId, order);
                return true;
            }
        }
        return false;
    }

    public boolean cancelReservation(String reservationId) {
        if(reservations.containsKey(reservationId))
        {
            HashMap<String, Integer> orders = reservations.get(reservationId);
           for(HashMap.Entry<String, Integer> entry : orders.entrySet())
           {
               add(entry.getKey(), entry.getValue());
           }
            reservations.remove(reservationId);
           return true;
        }
        return false;
    }
}
