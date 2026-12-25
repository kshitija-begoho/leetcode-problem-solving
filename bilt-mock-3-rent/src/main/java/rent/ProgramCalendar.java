package rent;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/** Turns the bank's timestamps into the program's calendar dates. */
final class ProgramCalendar {
    static final ZoneId PROGRAM_ZONE = ZoneId.of("America/New_York");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    LocalDate dateOf(Instant paidAt) {
        return paidAt.atZone(ZoneOffset.UTC).toLocalDate();
    }

    String statementMonth(Instant paidAt) {
        return dateOf(paidAt).format(MONTH);
    }
}
