package settlement;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;

public final class PartnerSettlementProcessor {
    private final Connection database;
    private final SettlementRepository repository;

    /** The caller owns the connection and supplies it with auto-commit disabled. */
    public PartnerSettlementProcessor(Connection database) throws IOException {
        this.database = database;
        this.repository = new SettlementRepository(database);
    }

    public void process(Reader input) throws IOException, SQLException {
        BufferedReader csv = new BufferedReader(input);
        csv.readLine();
        for (String line = csv.readLine(); line != null; line = csv.readLine()) {
            if (!line.isBlank()) {
                settle(Purchase.parse(line));
            }
        }
    }

    private void settle(Purchase purchase) throws SQLException {
        try {
            if (!repository.hasCredit(purchase)) {
                int rate = repository.offerRate(purchase);
                int points = purchase.amount().multiply(BigDecimal.valueOf(rate))
                        .setScale(0, RoundingMode.DOWN).intValueExact();
                repository.recordCredit(purchase, points);
                database.commit();
                repository.addToWallet(purchase.memberId(), points);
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
