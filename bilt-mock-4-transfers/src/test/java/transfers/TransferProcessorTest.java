package transfers;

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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferProcessorTest {
    private Connection database;
    private final List<String> partnerCalls = new ArrayList<>();
    private final PartnerClient workingPartner =
            (memberId, partnerCode, miles) -> partnerCalls.add(memberId + " " + partnerCode + " " + miles);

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
    void ordinaryTransferMovesPointsToThePartner() throws Exception {
        process(workingPartner, "t1,member-1,AERO,2000\n");

        assertEquals(Map.of("t1", new Transfer("COMPLETED", 2000, 2000)), transfers());
        assertEquals(3000, balance("member-1"));
        assertEquals(List.of("member-1 AERO 2000"), partnerCalls);
    }

    @Test
    void partnerOutageGivesThePointsBackAndTheFileContinues() throws Exception {
        PartnerClient downForOneCall = (memberId, partnerCode, miles) -> {
            if (partnerCalls.isEmpty()) {
                partnerCalls.add("timeout");
                throw new PartnerClient.Unavailable("partner timed out");
            }
            partnerCalls.add(memberId + " " + partnerCode + " " + miles);
        };

        process(downForOneCall, """
                t1,member-1,AERO,2000
                t2,member-1,AERO,1000
                """);

        assertEquals(Map.of("t1", "FAILED", "t2", "COMPLETED"), statuses());
        assertEquals(4000, balance("member-1"));
    }

    @Test
    void milesFollowThePartnersRate() throws Exception {
        process(workingPartner, "t1,member-1,SKYWAYS,2000\n");

        assertEquals(Map.of("t1", new Transfer("COMPLETED", 2000, 3000)), transfers());
        assertEquals(3000, balance("member-1"));
        assertEquals(List.of("member-1 SKYWAYS 3000"), partnerCalls);
    }

    @Test
    void transferAboveTheBalanceIsRejectedAndTheFileContinues() throws Exception {
        process(workingPartner, """
                t1,member-2,AERO,2000
                t2,member-2,AERO,1000
                """);

        assertEquals(Map.of("t1", "REJECTED", "t2", "COMPLETED"), statuses());
        assertEquals(500, balance("member-2"));
        assertEquals(List.of("member-2 AERO 1000"), partnerCalls);
    }

    @Test
    void transfersBelowTheMinimumOrOffTheStepAreRejected() throws Exception {
        process(workingPartner, """
                t1,member-1,AERO,900
                t2,member-1,AERO,1050
                t3,member-1,AERO,1100
                """);

        assertEquals(Map.of("t1", "REJECTED", "t2", "REJECTED", "t3", "COMPLETED"), statuses());
        assertEquals(3900, balance("member-1"));
        assertEquals(List.of("member-1 AERO 1100"), partnerCalls);
    }

    private void process(PartnerClient partner, String rows) throws Exception {
        new TransferProcessor(database, partner)
                .process(new StringReader("transfer_id,member_id,partner_code,points\n" + rows));
    }

    private Map<String, Transfer> transfers() throws SQLException {
        Map<String, Transfer> found = new LinkedHashMap<>();
        try (var rows = database.createStatement()
                .executeQuery("SELECT transfer_id, status, points, miles FROM transfers ORDER BY transfer_id")) {
            while (rows.next()) {
                found.put(rows.getString("transfer_id"),
                        new Transfer(rows.getString("status"), rows.getInt("points"), rows.getInt("miles")));
            }
        }
        return found;
    }

    private Map<String, String> statuses() throws SQLException {
        Map<String, String> found = new LinkedHashMap<>();
        transfers().forEach((id, transfer) -> found.put(id, transfer.status()));
        return found;
    }

    private int balance(String memberId) throws SQLException {
        try (var statement = database.prepareStatement("SELECT points FROM balances WHERE member_id = ?")) {
            statement.setString(1, memberId);
            try (var rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    private static Reader resource(String name) {
        return new InputStreamReader(TransferProcessorTest.class.getResourceAsStream(name), StandardCharsets.UTF_8);
    }

    private record Transfer(String status, int points, int miles) {
    }
}
