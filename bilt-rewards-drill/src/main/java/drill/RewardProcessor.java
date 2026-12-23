package drill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads merchants, then processes a batch of transactions:
 * looks up the merchant's category, computes points, and stores the transaction with its points.
 *
 * Requirements:
 *  - Re-running the same batch must not award points twice (the bank re-sends files).
 *  - A transaction for an unknown merchant is rejected and reported; the rest of the batch still goes through.
 */
public class RewardProcessor {
    private final Connection db;
    private final PointsCalculator calculator = new PointsCalculator();

    public RewardProcessor(Connection db) {
        this.db = db;
    }

    public void loadMerchants(List<Merchant> merchants) throws SQLException {
        String sql = "INSERT INTO merchants (id, name, category) VALUES (?, ?, ?)";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            for (Merchant m : merchants) {
                ps.setString(1, m.id());
                ps.setString(2, m.name());
                ps.setString(3, m.category().name());
                ps.executeUpdate();
            }
        }
    }

    /** @return ids of rejected transactions */
    public List<String> process(List<Transaction> batch) throws SQLException {
        List<String> rejected = new ArrayList<>();
        String sql = "INSERT INTO transactions (id, user_id, merchant_id, amount, points) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            for (Transaction t : batch) {
                Category category = categoryOf(t.merchantId());
                int points = calculator.points(t.amount(), category);
                ps.setString(1, t.id());
                ps.setString(2, t.userId());
                ps.setString(3, t.merchantId());
                ps.setBigDecimal(4, t.amount());
                ps.setInt(5, points);
                ps.executeUpdate();
            }
        }
        return rejected;
    }

    public int totalPoints(String userId) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(
                "SELECT COALESCE(SUM(points), 0) FROM transactions WHERE user_id = ?")) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Category categoryOf(String merchantId) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("SELECT category FROM merchants WHERE id = ?")) {
            ps.setString(1, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Category.valueOf(rs.getString(1)) : Category.OTHER;
            }
        }
    }
}
