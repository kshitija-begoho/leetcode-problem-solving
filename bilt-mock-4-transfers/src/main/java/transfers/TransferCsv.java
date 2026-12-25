package transfers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/** Reads {@code transfer_id,member_id,partner_code,points}. Skips the header, blank lines and malformed rows. */
final class TransferCsv {
    private static final String HEADER = "transfer_id,member_id,partner_code,points";

    List<TransferRequest> read(Reader input) throws IOException {
        List<TransferRequest> requests = new ArrayList<>();
        BufferedReader lines = new BufferedReader(input);
        String line;
        while ((line = lines.readLine()) != null) {
            if (line.isBlank() || line.strip().equals(HEADER)) {
                continue;
            }
            String[] fields = line.split(",", -1);
            if (fields.length != 4 || fields[0].isBlank() || fields[1].isBlank() || fields[2].isBlank()) {
                continue;
            }
            try {
                int points = Integer.parseInt(fields[3].strip());
                requests.add(new TransferRequest(fields[0].strip(), fields[1].strip(),
                        fields[2].strip().toUpperCase(), points));
            } catch (NumberFormatException notANumber) {
                // malformed points: skip the row
            }
        }
        return requests;
    }
}
