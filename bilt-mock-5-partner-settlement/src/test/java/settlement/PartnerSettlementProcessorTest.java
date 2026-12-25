package settlement;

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
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PartnerSettlementProcessorTest {
    private Connection database;
    private PartnerSettlementProcessor processor;

    @BeforeEach
    void setUp() throws Exception {
        database = DriverManager.getConnection("jdbc:h2:mem:;MODE=PostgreSQL");
        try (Reader schema = new InputStreamReader(getClass().getResourceAsStream("/schema.sql"),
                StandardCharsets.UTF_8)) {
            RunScript.execute(database, schema);
        }
        database.setAutoCommit(false);
        processor = new PartnerSettlementProcessor(database);
    }

    @AfterEach
    void closeDatabase() throws SQLException {
        database.close();
    }

    @Test
    void creditsOrdinaryPurchaseAndRoundsDownAfterMultiplying() throws Exception {
        process("CAFE,ordinary,ada,2027-01-20,12.75\n");

        assertEquals(Map.of("CAFE/ordinary", 25), ledger());
        assertEquals(125, balance("ada"));
    }

    @Test
    void preservesTheFirstCreditWhenAnEventIsReplayed() throws Exception {
        process("OTHER,repeat,ada,2027-02-01,4.99\n");
        process("OTHER,repeat,bea,2027-02-03,50.00\n");

        assertEquals(Map.of("OTHER/repeat", 4), ledger());
        assertEquals(104, balance("ada"));
        assertEquals(0, balance("bea"));
    }

    @Test
    void usesOfferActiveOnPurchaseDate() throws Exception {
        process("""
                CAFE,before,ada,2027-02-09,4.00
                CAFE,starts,ada,2027-02-10,4.00
                CAFE,last-day,ada,2027-02-14,4.00
                CAFE,ends,ada,2027-02-15,4.00
                RAIL,expired,ada,2027-02-08,4.00
                """);

        assertEquals(Map.of("CAFE/before", 8, "CAFE/starts", 20, "CAFE/last-day", 20,
                "CAFE/ends", 8, "RAIL/expired", 4), ledger());
        assertEquals(160, balance("ada"));
    }

    @Test
    void acceptsSameEventIdFromDifferentPartners() throws Exception {
        process("""
                CAFE,overlap,ada,2027-02-02,6.00
                RAIL,overlap,bea,2027-02-02,6.00
                """);

        assertEquals(Map.of("CAFE/overlap", 12, "RAIL/overlap", 18), ledger());
        assertEquals(112, balance("ada"));
        assertEquals(18, balance("bea"));
    }

    @Test
    void rollsBackUncreditedEventAndRecoversOnReplay() throws Exception {
        String batch = """
                OTHER,first,ada,2027-02-02,4.00
                OTHER,missing,cal,2027-02-02,7.00
                OTHER,last,ada,2027-02-02,3.00
                """;

        SQLException failure = assertThrows(SQLException.class, () -> process(batch));
        assertEquals("No wallet for member cal", failure.getMessage());
        assertEquals(Map.of("OTHER/first", 4), ledger());
        assertEquals(104, balance("ada"));

        try (var statement = database.createStatement()) {
            statement.executeUpdate("INSERT INTO member_wallets (member_id, balance) VALUES ('cal', 0)");
        }
        database.commit();
        process(batch);

        assertEquals(Map.of("OTHER/first", 4, "OTHER/missing", 7, "OTHER/last", 3), ledger());
        assertEquals(107, balance("ada"));
        assertEquals(7, balance("cal"));
    }

    private void process(String rows) throws Exception {
        processor.process(new StringReader("partner_code,event_id,member_id,purchased_on,amount\n" + rows));
    }

    private Map<String, Integer> ledger() throws SQLException {
        Map<String, Integer> credits = new HashMap<>();
        try (var statement = database.createStatement();
             var rows = statement.executeQuery("SELECT partner_code, event_id, points FROM credit_ledger")) {
            while (rows.next()) {
                credits.put(rows.getString(1) + "/" + rows.getString(2), rows.getInt(3));
            }
        }
        return credits;
    }

    private long balance(String memberId) throws SQLException {
        try (var query = database.prepareStatement("SELECT balance FROM member_wallets WHERE member_id = ?")) {
            query.setString(1, memberId);
            try (var rows = query.executeQuery()) {
                if (!rows.next()) {
                    throw new AssertionError("Missing test wallet " + memberId);
                }
                return rows.getLong(1);
            }
        }
    }
}
