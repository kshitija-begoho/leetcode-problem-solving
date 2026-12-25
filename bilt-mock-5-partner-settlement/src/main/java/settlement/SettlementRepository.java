package settlement;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

final class SettlementRepository {
    private final Connection database;
    private final String offerRateSql;

    SettlementRepository(Connection database) throws IOException {
        this.database = database;
        try (InputStream sql = SettlementRepository.class.getResourceAsStream("/offer-rate.sql")) {
            if (sql == null) {
                throw new IOException("Missing offer-rate.sql");
            }
            offerRateSql = new String(sql.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    boolean hasCredit(Purchase purchase) throws SQLException {
        try (var query = database.prepareStatement("SELECT 1 FROM credit_ledger WHERE event_id = ?")) {
            query.setString(1, purchase.eventId());
            try (var rows = query.executeQuery()) {
                return rows.next();
            }
        }
    }

    int offerRate(Purchase purchase) throws SQLException {
        try (var query = database.prepareStatement(offerRateSql)) {
            query.setObject(1, purchase.purchasedOn());
            query.setString(2, purchase.partnerCode());
            try (var rows = query.executeQuery()) {
                return rows.next() ? rows.getInt("points_per_dollar") : 1;
            }
        }
    }

    void recordCredit(Purchase purchase, int points) throws SQLException {
        try (var insert = database.prepareStatement("""
                INSERT INTO credit_ledger (partner_code, event_id, member_id, points)
                VALUES (?, ?, ?, ?)
                """)) {
            insert.setString(1, purchase.partnerCode());
            insert.setString(2, purchase.eventId());
            insert.setString(3, purchase.memberId());
            insert.setInt(4, points);
            insert.executeUpdate();
        }
    }

    void addToWallet(String memberId, int points) throws SQLException {
        try (var update = database.prepareStatement("""
                UPDATE member_wallets SET balance = balance + ? WHERE member_id = ?
                """)) {
            update.setInt(1, points);
            update.setString(2, memberId);
            if (update.executeUpdate() != 1) {
                throw new SQLException("No wallet for member " + memberId);
            }
        }
    }
}
