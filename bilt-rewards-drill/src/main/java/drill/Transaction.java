package drill;

import java.math.BigDecimal;

/** A card transaction. A negative amount is a refund. */
public record Transaction(String id, String userId, String merchantId, BigDecimal amount) {}
