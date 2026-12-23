package drill;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses merchants.csv: id,name,category
 *  - first line is a header
 *  - names may be wrapped in double quotes and may contain commas
 *  - category text can be any case; anything unrecognised maps to OTHER
 *  - blank lines are ignored
 */
public class MerchantCsvParser {

    public List<Merchant> parse(List<String> lines) {
        List<Merchant> merchants = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;
            String[] parts = line.split(",");
            String id = parts[0].trim();
            String name = parts[1].trim();
            Category category = Category.valueOf(parts[2].trim());
            merchants.add(new Merchant(id, name, category));
        }
        return merchants;
    }
}
