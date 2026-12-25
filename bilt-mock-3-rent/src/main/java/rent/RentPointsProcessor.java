package rent;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public final class RentPointsProcessor {
    static final int MONTHLY_BASE_CAP = 10_000;
    static final int ON_TIME_BONUS = 250;
    static final int ON_TIME_LAST_DAY = 5;

    private final Connection database;
    private final RentPointsRepository repository;
    private final RentCsv csv = new RentCsv();
    private final ProgramCalendar calendar = new ProgramCalendar();

    /** Uses a dedicated JDBC connection with auto-commit disabled. The caller owns the connection. */
    public RentPointsProcessor(Connection database) throws IOException {
        this.database = database;
        this.repository = new RentPointsRepository(database);
    }

    public void process(Reader input) throws IOException, SQLException {
        for (RentPayment payment : csv.read(input)) {
            try {
                String month = calendar.statementMonth(payment.paidAt());
                if (repository.stage(payment, month)) {
                    int base = basePoints(payment, month);
                    int bonus = bonusPoints(payment);
                    repository.savePoints(payment, month, base, bonus);
                }
                database.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    database.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }

    private int basePoints(RentPayment payment, String month) throws SQLException {
        int points = payment.amount().setScale(0, RoundingMode.FLOOR).intValueExact();
        if (points <= 0) {
            return points;
        }
        int remaining = Math.max(0, MONTHLY_BASE_CAP - repository.usedThisMonth(payment.memberId(), month));
        return Math.min(points, remaining);
    }

    private int bonusPoints(RentPayment payment) {
        if (payment.amount().signum() <= 0) {
            return 0;
        }
        LocalDate paidOn = calendar.dateOf(payment.paidAt());
        return paidOn.getDayOfMonth() <= ON_TIME_LAST_DAY ? ON_TIME_BONUS : 0;
    }
}
