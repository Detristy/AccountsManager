package accounts.ui.command;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.service.RecordManager;
import accounts.ui.ConsoleHelper;
import accounts.ui.MenuCommand;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class RecordsBalanceCommand implements MenuCommand {
    private final RecordManager manager;
    private final ArrayList<accounts.model.Record> records;

    public RecordsBalanceCommand(RecordManager manager){
        this.manager = manager;
        records = manager.getRecords();
    }
    public RecordsBalanceCommand(RecordManager manager,ArrayList<accounts.model.Record> records){
        this.manager = manager;
        this.records = records;
    }

    /**
     * 对 BigDecimal 四舍五入取两位小数
     */
    private static BigDecimal round(BigDecimal value){
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static void showBalance(BigDecimal balance){
        System.out.println("Your balance is: "+round(balance));
    }

    @Override
    public String getTitle(){
        return "Get Balance";
    }
    @Override
    public void execute(){
        ConsoleHelper.printSuccess("got balance");
        showBalance(round(manager.calculateBalance()));
    }
}
