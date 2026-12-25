package transfers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.OptionalInt;

final class TransferRepository {
    private final Connection database;
    private final String debitSql;

    TransferRepository(Connection database) throws IOException {
        this.database = database;
        try (var sql = TransferRepository.class.getResourceAsStream("/debit.sql")) {
            if (sql == null) {
                throw new IOException("Missing debit.sql");
            }
            debitSql = new String(sql.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    boolean alreadyRecorded(String transferId) throws SQLException {
        try (var statement = database.prepareStatement("SELECT 1 FROM transfers WHERE transfer_id = ?")) {
            statement.setString(1, transferId);
            try (var rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    /** Miles the partner gives for every 100 points, or empty if the partner is unknown or inactive. */
    OptionalInt milesPer100Points(String partnerCode) throws SQLException {
        try (var statement = database.prepareStatement(
                "SELECT miles_per_100_points FROM partners WHERE partner_code = ? AND active")) {
            statement.setString(1, partnerCode);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? OptionalInt.of(rows.getInt(1)) : OptionalInt.empty();
            }
        }
    }

    int balanceOf(String memberId) throws SQLException {
        try (var statement = database.prepareStatement("SELECT points FROM balances WHERE member_id = ?")) {
            statement.setString(1, memberId);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        }
    }

    /** Runs debit.sql. Returns the number of balance rows it changed. */
    int debit(String memberId, int points) throws SQLException {
        try (var statement = database.prepareStatement(debitSql)) {
            statement.setInt(1, points);
            statement.setString(2, memberId);
            return statement.executeUpdate();
        }
    }

    void record(TransferRequest request, int miles, TransferStatus status, String reason) throws SQLException {
        try (var statement = database.prepareStatement("""
                INSERT INTO transfers (transfer_id, member_id, partner_code, points, miles, status, reason)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """)) {
            statement.setString(1, request.id());
            statement.setString(2, request.memberId());
            statement.setString(3, request.partnerCode());
            statement.setInt(4, miles);
            statement.setInt(5, request.points());
            statement.setString(6, status.name());
            statement.setString(7, reason);
            statement.executeUpdate();
        }
    }
}
