package accounts.ui.command;

import accounts.model.RecordType;
import accounts.service.RecordManager;
import accounts.ui.ConsoleHelper;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecordAddCommand implements MenuCommand {
    private final RecordManager manager;
    private final ConsoleInput input;
    public RecordAddCommand(RecordManager manager, ConsoleInput input) {
        this.input = input;
        this.manager = manager;
    }
    @Override
    public String getTitle(){
        return "Add Record";
    }
    @Override
    public void execute() {
        String name = input.readLine("Please enter the name: ");
        BigDecimal price = input.readPositiveBigDecimal("Please enter the price: ");
        RecordType type = input.readRecordType();
        LocalDate date = input.readDate("Please enter the date (yyyy-MM-dd, or enter for today): ");
        if (input.readConfirm("Do you want to add the remark? (Y/N): ")){
            String remark = input.readLine("Please enter the remark: ");
            manager.addRecord(name,price,type,remark,date);
            ConsoleHelper.printSuccess("added");
        }
        else {
            manager.addRecord(name,price,type,date);
            ConsoleHelper.printSuccess("added");
        }
        ConsoleHelper.saveAndReport(manager);
    }
}
