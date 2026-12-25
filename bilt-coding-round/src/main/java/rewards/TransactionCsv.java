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
            //Add length check
            
            if(isValid(fields))
            {
           
                
            transactions.add(new Transaction(
                    fields[0].strip(), fields[1].strip(), new BigDecimal(fields[2].strip())));
                     }
                    
        }
        return transactions;
    }

    //helper
    private boolean isValid(String[] fields)
    {

        if(fields.length != 3)
        {
            return false;
        }
        for(int str=0; str < fields.length; str++)
        {
            if(fields[str].isBlank())
            {
                return false;
            }
           
        }
        try{
          
             BigDecimal amount =   new BigDecimal(fields[2].strip());
               BigDecimal maxAmt = new BigDecimal("100000.00");
           if(amount.signum() <= 0 || amount.compareTo(maxAmt) > 0 || amount.stripTrailingZeros().scale() > 2)
           {
            return false;
           }

        } catch(NumberFormatException nfe)
        {
            return false;
        }

        
        return true;
        
    }
}
