package rewards;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class TransactionCsv {
    List<Transaction> read(Reader input) throws IOException {
        var reader = new BufferedReader(input);
        reader.readLine();

        List<Transaction> transactions = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            String[] fields = line.split(",", -1);
            transactions.add(new Transaction(
                    fields[0].strip(), fields[1].strip(), new BigDecimal(fields[2].strip())));
        }
        return transactions;
    }
}
