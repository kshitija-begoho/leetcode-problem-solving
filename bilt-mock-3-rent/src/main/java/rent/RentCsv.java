package rent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

final class RentCsv {
    List<RentPayment> read(Reader input) throws IOException {
        var reader = new BufferedReader(input);
        reader.readLine();

        List<RentPayment> payments = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            String[] fields = line.split(",", -1);
            payments.add(new RentPayment(fields[0].strip(), fields[1].strip(),
                    new BigDecimal(fields[2].strip()), Instant.parse(fields[3].strip()),
                    fields[4].strip()));
        }
        return payments;
    }
}
