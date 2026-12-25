package rent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

final class RentPointsRepository {
    private final Connection database;
    private final String monthlyUsageSql;

    RentPointsRepository(Connection database) throws IOException {
        this.database = database;
        try (var sql = RentPointsRepository.class.getResourceAsStream("/monthly-usage.sql")) {
            if (sql == null) {
                throw new IOException("Missing monthly-usage.sql");
            }
            monthlyUsageSql = new String(sql.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    boolean stage(RentPayment payment, String statementMonth) throws SQLException {
        try (var statement = database.prepareStatement("""
                INSERT INTO rent_payments (payment_id, member_id, amount, statement_month, reverses_payment_id)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT DO NOTHING
                """)) {
            statement.setString(1, payment.id());
            statement.setString(2, payment.memberId());
            statement.setBigDecimal(3, payment.amount());
            statement.setString(4, statementMonth);
            statement.setString(5, payment.isReversal() ? payment.reversesId() : null);
            return statement.executeUpdate() == 1;
        }
    }

    /** Points already counted against the member's monthly cap. */
    int usedThisMonth(String memberId, String statementMonth) throws SQLException {
        try (var statement = database.prepareStatement(monthlyUsageSql)) {
            statement.setString(1, memberId);
            statement.setString(2, statementMonth);
            try (var rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt("used");
            }
        }
    }

    void savePoints(RentPayment payment, String statementMonth, int basePoints, int bonusPoints)
            throws SQLException {
        try (var statement = database.prepareStatement("""
                INSERT INTO rent_points (payment_id, member_id, statement_month, base_points, bonus_points)
                VALUES (?, ?, ?, ?, ?)
                """)) {
            statement.setString(1, payment.id());
            statement.setString(2, payment.memberId());
            statement.setString(3, statementMonth);
            statement.setInt(4, basePoints);
            statement.setInt(5, bonusPoints);
            statement.executeUpdate();
        }
    }
}
