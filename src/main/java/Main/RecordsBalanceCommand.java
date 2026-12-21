package Main;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class RecordsBalanceCommand implements MenuCommand{
    private final RecordManager manager;
    public RecordsBalanceCommand(RecordManager manager){
        this.manager = manager;
    }

    /**
     * 对 BigDecimal 四舍五入取两位小数
     */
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
        ArrayList<Record> records = manager.getRecords();
        if (records.isEmpty()){
            ConsoleHelper.printFail("get balance");
            return;
        }
        for (Record record : records){
            if (record.getType() == RecordType.INCOME){
                balance = balance.add(record.getPrice());
            }
            else{
                balance = balance.subtract(record.getPrice());
            }
        }
        ConsoleHelper.printSuccess("got balance");
        showBalance(round(balance));
    }
}
