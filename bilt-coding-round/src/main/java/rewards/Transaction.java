package rewards;

import java.math.BigDecimal;

record Transaction(String id, String merchantCode, BigDecimal amount) {}
