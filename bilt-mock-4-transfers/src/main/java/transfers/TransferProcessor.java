package transfers;

import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.OptionalInt;

public final class TransferProcessor {
    private final Connection database;
    private final TransferRepository repository;
    private final PartnerClient partner;
    private final TransferCsv csv = new TransferCsv();

    /** Uses a dedicated JDBC connection with auto-commit disabled. The caller owns the connection. */
    public TransferProcessor(Connection database, PartnerClient partner) throws IOException {
        this.database = database;
        this.repository = new TransferRepository(database);
        this.partner = partner;
    }

    public void process(Reader input) throws IOException, SQLException {
        for (TransferRequest request : csv.read(input)) {
            try {
                if (!repository.alreadyRecorded(request.id())) {
                    transfer(request);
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

    private void transfer(TransferRequest request) throws SQLException {
        OptionalInt rate = repository.milesPer100Points(request.partnerCode());
        if (rate.isEmpty()) {
            repository.record(request, 0, TransferStatus.REJECTED, "unknown partner");
            return;
        }
        int miles = request.points() * rate.getAsInt() / 100;

        repository.debit(request.memberId(), request.points());
        try {
            partner.credit(request.memberId(), request.partnerCode(), miles);
        } catch (PartnerClient.Unavailable outage) {
            database.rollback();
            repository.record(request, 0, TransferStatus.FAILED, outage.getMessage());
            return;
        }
        repository.record(request, miles, TransferStatus.COMPLETED, null);
    }
}
