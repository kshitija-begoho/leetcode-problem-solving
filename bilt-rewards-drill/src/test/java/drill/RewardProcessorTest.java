package drill;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RewardProcessorTest {
    private RewardProcessor processor;

    @BeforeEach
    void setUp() throws Exception {
        Connection db = Database.create();
        processor = new RewardProcessor(db);
        processor.loadMerchants(List.of(
                new Merchant("M1", "Blue Bottle", Category.RESTAURANT),
                new Merchant("M2", "Delta", Category.TRAVEL),
                new Merchant("M9", "Landlord LLC", Category.RENT)));
    }

    private static Transaction tx(String id, String user, String merchant, String amount) {
        return new Transaction(id, user, merchant, new BigDecimal(amount));
    }

    @Test
    void awardsPointsForTravelBatch() throws Exception {
        processor.process(List.of(tx("T1", "U1", "M2", "50.00"), tx("T2", "U1", "M9", "1500.00")));
        assertEquals(100 + 1500, processor.totalPoints("U1"));
    }

    @Test
    void reprocessingTheSameBatchDoesNotAwardTwice() throws Exception {
        List<Transaction> batch = List.of(tx("T1", "U1", "M2", "50.00"), tx("T2", "U1", "M2", "25.00"));
        processor.process(batch);
        processor.process(batch);   // the bank re-sent the same file
        assertEquals(150, processor.totalPoints("U1"));
    }

    @Test
    void unknownMerchantIsRejectedAndTheRestStillProcess() throws Exception {
        List<String> rejected = processor.process(List.of(
                tx("T1", "U1", "M2", "10.00"),
                tx("T2", "U1", "NOPE", "99.00"),
                tx("T3", "U1", "M2", "5.00")));
        assertEquals(List.of("T2"), rejected);
        assertEquals(30, processor.totalPoints("U1"));
    }
}
