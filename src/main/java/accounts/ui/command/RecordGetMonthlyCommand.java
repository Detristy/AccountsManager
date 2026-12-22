package accounts.ui.command;

import accounts.model.Record;
import accounts.service.RecordManager;
import accounts.ui.ConsoleHelper;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;

import java.time.YearMonth;
import java.util.ArrayList;

public class RecordGetMonthlyCommand implements MenuCommand {
    private final RecordManager manager;
    private final ConsoleInput input;

    public RecordGetMonthlyCommand(RecordManager manager, ConsoleInput input) {
        this.manager = manager;
        this.input = input;
    }

    @Override
    public String getTitle(){
        return "Monthly";
    }

    @Override
    public void execute() {
        YearMonth month = input.readYearMonth("Please enter the month (yyyy-MM, or enter for this month): ");
        ArrayList<Record> records = manager.getRecordsByMonth(month);
        if (records == null || records.isEmpty()) {
            System.out.println("No records found for this month!");
        }
        else{
            ConsoleHelper.printTable(records);
            RecordsBalanceCommand balanceCommand = new RecordsBalanceCommand(manager,records);
            balanceCommand.execute();
        }
    }
}
