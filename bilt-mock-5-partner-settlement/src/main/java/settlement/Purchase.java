package settlement;

import java.math.BigDecimal;
import java.time.LocalDate;

record Purchase(String partnerCode, String eventId, String memberId, LocalDate purchasedOn,
                BigDecimal amount) {
    static Purchase parse(String line) {
        String[] fields = line.split(",", -1);
        return new Purchase(fields[0].strip(), fields[1].strip(), fields[2].strip(),
                LocalDate.parse(fields[3].strip()), new BigDecimal(fields[4].strip()));
    }
}
