package rewards;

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

class RewardProcessorTest {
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
    void storesBaseAndBonusForOrdinaryPurchase() throws Exception {
        process("single,M672,8.75\n", id -> 6);

        assertEquals(Map.of("single", new Points(8, 6)), rewards());
    }

    @Test
    void usesMerchantCategoryWhenCalculatingBasePoints() throws Exception {
        process("""
                dinner,M145,12.99
                grocery,M672,12.99
                unlisted,M999,12.99
                """, id -> 0);

        assertEquals(Map.of("dinner", new Points(38, 0), "grocery", new Points(12, 0),
                "unlisted", new Points(12, 0)), rewards());
    }

    @Test
    void importsGoodRowsOnceAcrossMalformedRowsAndReplays() throws Exception {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        var processor = new RewardProcessor(database, id -> {
            attempts.merge(id, 1, Integer::sum);
            return 0;
        });
        try (Reader csv = resource("/mixed-batch.csv")) {
            processor.process(csv);
        }
        try (Reader csv = resource("/mixed-batch.csv")) {
            processor.process(csv);
        }

        assertEquals(Map.of("sale-1", new Points(12, 0), "later-valid", new Points(3, 0),
                "sale-2", new Points(9, 0)), rewards());
        assertEquals(Map.of("sale-1", 1, "later-valid", 1, "sale-2", 1), attempts);
    }

    @Test
    void retriesTransientErrorsWithinTheLimitAndKeepsProcessing() throws Exception {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        process("""
                recovers,M672,9.00
                unavailable,M672,11.00
                next,M672,5.00
                """, id -> {
            int attempt = attempts.merge(id, 1, Integer::sum);
            if (id.equals("unavailable") || (id.equals("recovers") && attempt == 1)) {
                throw new BonusClient.Unavailable(true);
            }
            return 4;
        });
        //order should be last in first out (reversed) and recovers bonus is not correct, fetch from rewards table
        assertEquals(Map.of("recovers", new Points(9, 4), "unavailable", new Points(11, 0),
                "next", new Points(5, 4)), rewards());
        assertEquals(Map.of("recovers", 2, "unavailable", 2, "next", 1), attempts);
    }

    @Test
    void keepsBasePointsWithoutRetryingPermanentErrors() throws Exception {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        process("declined,M672,7.00\n", id -> {
            attempts.merge(id, 1, Integer::sum);
            throw new BonusClient.Unavailable(false);
        });

        assertEquals(Map.of("declined", new Points(7, 0)), rewards());
        assertEquals(Map.of("declined", 1), attempts);
    }

    private void process(String rows, BonusClient bonus) throws Exception {
        var processor = new RewardProcessor(database, bonus);
        processor.process(new StringReader("transaction_id,merchant_code,amount\n" + rows));
    }

    private Map<String, Points> rewards() throws SQLException {
        Map<String, Points> results = new LinkedHashMap<>();
        try (var statement = database.createStatement();
             var rows = statement.executeQuery("SELECT transaction_id, base_points, bonus_points FROM rewards")) {
            while (rows.next()) {
                results.put(rows.getString(1), new Points(rows.getInt(2), rows.getInt(3)));
            }
        }
        return results;
    }

    private static Reader resource(String name) {
        return new InputStreamReader(RewardProcessorTest.class.getResourceAsStream(name), StandardCharsets.UTF_8);
    }

    private record Points(int base, int bonus) {}
}
