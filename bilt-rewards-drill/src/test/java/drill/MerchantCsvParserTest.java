package drill;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MerchantCsvParserTest {
    private final MerchantCsvParser parser = new MerchantCsvParser();

    @Test
    void parsesSimpleRowsAndSkipsHeaderAndBlankLines() {
        List<Merchant> m = parser.parse(List.of(
                "id,name,category",
                "M1,Blue Bottle,RESTAURANT",
                "",
                "M2,Delta,TRAVEL"));
        assertEquals(2, m.size());
        assertEquals(new Merchant("M2", "Delta", Category.TRAVEL), m.get(1));
    }

    @Test
    void quotedNameMayContainComma() {
        List<Merchant> m = parser.parse(List.of(
                "id,name,category",
                "M3,\"Joe's Pizza, Inc.\",RESTAURANT"));
        assertEquals(new Merchant("M3", "Joe's Pizza, Inc.", Category.RESTAURANT), m.get(0));
    }

    @Test
    void categoryIsCaseInsensitiveAndUnknownMapsToOther() {
        List<Merchant> m = parser.parse(List.of(
                "id,name,category",
                "M4,Sweetgreen,restaurant",
                "M5,Corner Store,GROCERY"));
        assertEquals(Category.RESTAURANT, m.get(0).category());
        assertEquals(Category.OTHER, m.get(1).category());
    }
}
