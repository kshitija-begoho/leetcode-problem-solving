package rewards;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

final class RewardRepository {
    private final Connection database;
    private final String basePointsSql;

    RewardRepository(Connection database) throws IOException {
        this.database = database;
        try (var sql = RewardRepository.class.getResourceAsStream("/base-points.sql")) {
            if (sql == null) {
                throw new IOException("Missing base-points.sql");
            }
            basePointsSql = new String(sql.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    boolean stage(Transaction transaction) throws SQLException {
        try (var statement = database.prepareStatement("""
                INSERT INTO bank_transactions (transaction_id, merchant_code, amount)
                VALUES (?, ?, ?)
                ON CONFLICT DO NOTHING
                """)) {
            statement.setString(1, transaction.id());
            statement.setString(2, transaction.merchantCode());
            statement.setBigDecimal(3, transaction.amount());
            return statement.executeUpdate() == 1;
        }
    }

    int basePoints(String transactionId) throws SQLException {
        try (var statement = database.prepareStatement(basePointsSql)) {
            statement.setString(1, transactionId);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("No base points row for transaction " + transactionId);
                }
                return rows.getInt("base_points");
            }
        }
    }

    void saveReward(String transactionId, int basePoints, int bonusPoints) throws SQLException {
        try (var statement = database.prepareStatement("""
                INSERT INTO rewards (transaction_id, base_points, bonus_points)
                VALUES (?, ?, ?)
                """)) {
            statement.setString(1, transactionId);
            statement.setInt(2, basePoints);
            statement.setInt(3, bonusPoints);
            statement.executeUpdate();
        }
    }
}
