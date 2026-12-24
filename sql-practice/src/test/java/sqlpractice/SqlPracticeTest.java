package sqlpractice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * One test per file in sql/. Each test loads a fresh in-memory H2 database
 * (src/main/resources/schema.sql + data.sql), runs your query and compares rows.
 *
 * Rows are compared as "col1|col2|...". Numbers are compared by value,
 * so 250, 250.0 and 250.00 all match. NULL shows as "null". Row order matters.
 */
class SqlPracticeTest {
    private Connection db;

    @BeforeEach
    void setUp() throws Exception {
        db = DriverManager.getConnection("jdbc:h2:mem:practice;DB_CLOSE_DELAY=-1");
        try (Statement st = db.createStatement()) {
            st.execute(read("src/main/resources/schema.sql"));
            st.execute(read("src/main/resources/data.sql"));
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        try (Statement st = db.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        }
        db.close();
    }

    @Test void q01_inner_join() throws Exception {
        check("q01_inner_join", "T01|Asha|Blue Bottle", "T02|Asha|Delta", "T03|Asha|Whole Foods", "T04|Ben|Blue Bottle", "T05|Ben|Sweetgreen", "T06|Ben|Sweetgreen", "T07|Chen|Delta", "T08|Chen|Whole Foods", "T09|Chen|Whole Foods", "T10|Dina|Blue Bottle", "T11|Asha|Sweetgreen", "T12|Dina|Delta");
    }

    @Test void q02_left_join_is_null() throws Exception {
        check("q02_left_join_is_null", "Eli");
    }

    @Test void q03_left_join_count_zero() throws Exception {
        check("q03_left_join_count_zero", "U1|4", "U2|3", "U3|3", "U4|2", "U5|0");
    }

    @Test void q04_self_join() throws Exception {
        check("q04_self_join", "Ben|Asha", "Chen|Asha", "Dina|Ben");
    }

    @Test void q05_right_join() throws Exception {
        check("q05_right_join", "Never Used Co");
    }

    @Test void q06_join_rules_coalesce_truncate() throws Exception {
        check("q06_join_rules_coalesce_truncate", "T01|59", "T02|500", "T03|45", "T04|36", "T05|47", "T06|-47", "T07|800", "T08|80", "T09|80", "T10|25", "T11|66", "T12|240");
    }

    @Test void q07_group_by_having() throws Exception {
        check("q07_group_by_having", "Delta|770", "Whole Foods|205.7");
    }

    @Test void q08_case_inside_sum_pivot() throws Exception {
        check("q08_case_inside_sum_pivot", "U1|41.99|250", "U2|12.25|0", "U3|0|400", "U4|8.4|120");
    }

    @Test void q09_rounding_functions() throws Exception {
        check("q09_rounding_functions", "T01|30|29|30|29", "T06|-24|-24|-23|-23");
    }

    @Test void q10_coalesce_total() throws Exception {
        check("q10_coalesce_total", "Asha|337.49", "Ben|12.25", "Chen|560.2", "Dina|128.4", "Eli|0");
    }

    @Test void q11_count_distinct() throws Exception {
        check("q11_count_distinct", "U1|4", "U2|2", "U3|2", "U4|2");
    }

    @Test void q12_scalar_subquery() throws Exception {
        check("q12_scalar_subquery", "T02", "T07", "T12");
    }

    @Test void q13_in_subquery() throws Exception {
        check("q13_in_subquery", "Asha", "Ben", "Dina");
    }

    @Test void q14_not_exists() throws Exception {
        check("q14_not_exists", "Asha", "Chen", "Dina");
    }

    @Test void q15_correlated_subquery_max() throws Exception {
        check("q15_correlated_subquery_max", "U1|T02|250", "U2|T05|15.75", "U3|T07|400", "U4|T12|120");
    }

    @Test void q16_derived_table_avg() throws Exception {
        check("q16_derived_table_avg", "259.59");
    }

    @Test void q17_cte() throws Exception {
        check("q17_cte", "U1", "U3");
    }

    @Test void q18_row_number_latest() throws Exception {
        check("q18_row_number_latest", "U1|T11", "U2|T06", "U3|T09", "U4|T12");
    }

    @Test void q19_rank_vs_dense_rank() throws Exception {
        check("q19_rank_vs_dense_rank", "U1|4|1|1", "U2|3|2|2", "U3|3|2|2", "U4|2|4|3");
    }

    @Test void q20_running_total() throws Exception {
        check("q20_running_total", "T01|19.99|19.99", "T02|250|269.99", "T03|45.5|315.49", "T11|22|337.49");
    }

    @Test void q21_lag() throws Exception {
        check("q21_lag", "T04|null", "T05|3", "T06|1");
    }

    @Test void q22_dates_extract() throws Exception {
        check("q22_dates_extract", "2026|11|327.74", "2026|12|710.6");
    }

    @Test void q23_find_duplicates() throws Exception {
        check("q23_find_duplicates", "U3|M4|80.1|2026-12-02|2");
    }

    @Test void q24_second_highest() throws Exception {
        check("q24_second_highest", "U1");
    }

    @Test void q25_union_all() throws Exception {
        check("q25_union_all", "Asha|USER", "Ben|USER", "Blue Bottle|MERCHANT", "Chen|USER", "Delta|MERCHANT", "Dina|USER", "Eli|USER", "Never Used Co|MERCHANT", "Sweetgreen|MERCHANT", "Whole Foods|MERCHANT");
    }

    // ---------- helpers ----------

    private void check(String file, String... expectedRows) throws Exception {
        String sql = stripComments(read("sql/" + file + ".sql"));
        if (sql.isEmpty()) fail("Write your query in sql/" + file + ".sql");
        if (sql.endsWith(";")) sql = sql.substring(0, sql.length() - 1);
        List<String> actual = new ArrayList<>();
        try (Statement st = db.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                List<String> cells = new ArrayList<>();
                for (int c = 1; c <= cols; c++) cells.add(normalize(rs.getString(c)));
                actual.add(String.join("|", cells));
            }
        }
        assertEquals(List.of(expectedRows), actual);
    }

    private static String normalize(String value) {
        if (value == null) return "null";
        try {
            return new BigDecimal(value).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException notANumber) {
            return value;
        }
    }

    private static String stripComments(String text) {
        return text.lines()
                .filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"))
                .trim();
    }

    private static String read(String path) throws Exception {
        return Files.readString(Path.of(path));
    }
}
