package rent;

import java.math.BigDecimal;
import java.time.Instant;

/** reversesId is blank for an ordinary payment, or the payment_id this row reverses. */
record RentPayment(String id, String memberId, BigDecimal amount, Instant paidAt, String reversesId) {
    boolean isReversal() {
        return !reversesId.isEmpty();
    }
}
