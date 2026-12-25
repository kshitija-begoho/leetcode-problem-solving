package rent;

import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RentPointsProcessorTest {
    private Connection database;

    @BeforeEach
    void createDatabase() throws Exception {
        database = DriverManager.getConnection("jdbc:h2:mem:;MODE=PostgreSQL");
        try (Reader schema = resource("/schema.sql")) {
            RunScript.execute(database, schema);
        }
        database.setAutoCommit(false);
    }

    @AfterEach
    void closeDatabase() throws SQLException {
        database.close();
    }

    @Test
    void ordinaryOnTimePaymentEarnsBaseAndBonus() throws Exception {
        process("rent-jan,member-1,2000.00,2027-01-03T17:00:00Z,\n");

        assertEquals(Map.of("rent-jan", new Points(2000, 250)), points());
    }

    @Test
    void replayedPaymentIdIsIgnored() throws Exception {
        process("""
                rent-jan,member-1,2000.00,2027-01-03T17:00:00Z,
                rent-jan,member-1,2500.00,2027-01-04T17:00:00Z,
                """);

        assertEquals(Map.of("rent-jan", new Points(2000, 250)), points());
    }

    @Test
    void onTimeBonusUsesTheProgramCalendar() throws Exception {
        process("rent-feb,member-1,1500.00,2027-02-06T03:00:00Z,\n");

        assertEquals(Map.of("rent-feb", new Points(1500, 250)), points());
    }

    @Test
    void monthlyCapLimitsBasePointsOnly() throws Exception {
        process("""
                rent-jan,member-1,9000.00,2027-01-03T17:00:00Z,
                extra-jan,member-1,2000.00,2027-01-20T17:00:00Z,
                rent-feb,member-1,3000.00,2027-02-20T17:00:00Z,
                """);

        assertEquals(Map.of("rent-jan", new Points(9000, 250), "extra-jan", new Points(1000, 0),
                "rent-feb", new Points(3000, 0)), points());
    }

    @Test
    void reversalTakesBackExactlyWhatTheOriginalPaymentEarned() throws Exception {
        process("""
                rent-jan,member-2,1234.56,2027-01-03T17:00:00Z,
                reversal-1,member-2,-1234.56,2027-01-15T17:00:00Z,rent-jan
                """);

        assertEquals(Map.of("rent-jan", new Points(1234, 250), "reversal-1", new Points(-1234, -250)), points());
        assertEquals(0, balance("member-2"));
    }

    private void process(String rows) throws Exception {
        var processor = new RentPointsProcessor(database);
        processor.process(new StringReader("payment_id,member_id,amount,paid_at,reverses_payment_id\n" + rows));
    }

    private Map<String, Points> points() throws SQLException {
        Map<String, Points> results = new LinkedHashMap<>();
        try (var statement = database.createStatement();
             var rows = statement.executeQuery("SELECT payment_id, base_points, bonus_points FROM rent_points")) {
            while (rows.next()) {
                results.put(rows.getString(1), new Points(rows.getInt(2), rows.getInt(3)));
            }
        }
        return results;
    }

    private int balance(String memberId) throws SQLException {
        try (var statement = database.prepareStatement(
                "SELECT COALESCE(SUM(base_points + bonus_points), 0) FROM rent_points WHERE member_id = ?")) {
            statement.setString(1, memberId);
            try (var rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    private static Reader resource(String name) {
        return new InputStreamReader(RentPointsProcessorTest.class.getResourceAsStream(name), StandardCharsets.UTF_8);
    }

    private record Points(int base, int bonus) {}
}
