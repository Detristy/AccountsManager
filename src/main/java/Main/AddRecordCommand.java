package Main;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AddRecordCommand implements MenuCommand{
    private final RecordManager manager;
    private final ConsoleInput input;
    public AddRecordCommand(RecordManager manager, ConsoleInput input) {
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
            System.out.println("Successfully added!");
        }
        else {
            manager.addRecord(name,price,type,date);
            System.out.println("Successfully added!");
        }
        // 新增后实时落盘，防止异常退出丢失数据
        if (manager.saveRecords()) {
            System.out.println("Successfully saved!");
        }
        else {
            System.out.println("Failed to save!");
        }
    }
}
