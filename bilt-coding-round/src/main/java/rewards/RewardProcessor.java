package rewards;

import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.SQLException;

public final class RewardProcessor {
    private final Connection database;
    private final BonusClient bonusClient;
    private final RewardRepository repository;
    private final TransactionCsv csv = new TransactionCsv();

    /** Uses a dedicated JDBC connection with auto-commit disabled. The caller owns the connection. */
    public RewardProcessor(Connection database, BonusClient bonusClient) throws IOException {
        this.database = database;
        this.bonusClient = bonusClient;
        this.repository = new RewardRepository(database);
    }

    public void process(Reader input) throws IOException, SQLException,BonusClient.Unavailable  {
        for (Transaction transaction : csv.read(input)) {
            try {
                if (repository.stage(transaction)) {
                    int basePoints = repository.basePoints(transaction.id());
                    int bonusPoints = fetchBonus(transaction.id());
                    repository.saveReward(transaction.id(), basePoints, bonusPoints);
                }
                database.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    database.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }

    private int fetchBonus(String transactionId) throws BonusClient.Unavailable{
        try {
            return bonusClient.pointsFor(transactionId);
        } catch (BonusClient.Unavailable failure) {
            if(!failure.isRetryable())
            {
                return 0;
            }
             try {
            return bonusClient.pointsFor(transactionId);
        } catch (BonusClient.Unavailable secondFailure) {
            return 0;
        }
           
        }
        
    }
}
