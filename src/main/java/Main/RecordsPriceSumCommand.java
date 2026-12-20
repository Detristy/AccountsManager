package Main;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RecordsPriceSumCommand implements MenuCommand{
    private final RecordManager manager;
    public RecordsPriceSumCommand(RecordManager manager){
        this.manager = manager;
    }

    private static BigDecimal round(BigDecimal value){
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static void showBalance(BigDecimal balance){
        System.out.println("Your balance now is: "+round(balance));
    }

    @Override
    public String getTitle(){
        return "Get Balance";
    }
    @Override
    public void execute(){
        BigDecimal balance = BigDecimal.ZERO;
        for (Record record : manager.getRecords()){
            if (record.getType() == RecordType.INCOME){
                balance = balance.add(record.getPrice());
            }
            else{
                balance = balance.subtract(record.getPrice());
            }
        }
        showBalance(round(balance));
    }
}
