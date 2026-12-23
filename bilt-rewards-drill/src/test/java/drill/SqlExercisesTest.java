package drill;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/** Part 3: write the queries in sql/*.sql. Data is inserted directly, so these tests don't depend on Part 1 fixes. */
class SqlExercisesTest {
    private Connection db;

    @BeforeEach
    void setUp() throws Exception {
        db = Database.create();
        try (Statement st = db.createStatement()) {
            st.execute("INSERT INTO merchants VALUES ('M1','Blue Bottle','RESTAURANT'),('M2','Delta','TRAVEL'),"
                    + "('M3','Sweetgreen','RESTAURANT'),('M4','Never Used Co','OTHER')");
            st.execute("INSERT INTO transactions VALUES "
                    + "('T1','U1','M1',20.00,60),('T2','U1','M2',100.00,200),('T3','U2','M3',10.00,30),"
                    + "('T4','U2','M1',5.00,15),('T5','U3','M2',300.00,600),('T6','U1','M3',1.00,3)");
        }
    }

    private List<String> run(String file) throws Exception {
        String sql = Files.readString(Path.of("sql", file)).trim();
        if (sql.isEmpty() || sql.startsWith("-- TODO")) fail("Write your query in sql/" + file);
        List<String> rows = new ArrayList<>();
        try (Statement st = db.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                StringBuilder sb = new StringBuilder();
                for (int c = 1; c <= cols; c++) sb.append(c > 1 ? "|" : "").append(rs.getString(c));
                rows.add(sb.toString());
            }
        }
        return rows;
    }

    @Test
    void q1_restaurantPointsPerUser() throws Exception {
        // user_id | restaurant points, ordered by user_id. Only users with restaurant spend.
        assertEquals(List.of("U1|63", "U2|45"), run("q1_restaurant_points_per_user.sql"));
    }

    @Test
    void q2_merchantsWithoutTransactions() throws Exception {
        // merchant name only
        assertEquals(List.of("Never Used Co"), run("q2_merchants_without_transactions.sql"));
    }

    @Test
    void q3_top2MerchantsBySpend() throws Exception {
        // merchant name | total amount, highest first, only the top 2
        assertEquals(List.of("Delta|400.00", "Blue Bottle|25.00"), run("q3_top2_merchants_by_spend.sql"));
    }

    @Test
    void q4_pointsRecomputedWithCase() throws Exception {
        // user_id | points recomputed from AMOUNT (ignore the points column):
        // RESTAURANT x3, TRAVEL x2, everything else x1, rounded down. Ordered by user_id.
        assertEquals(List.of("U1|263", "U2|45", "U3|600"), run("q4_points_with_case.sql"));
    }
}
