package accounts.ui.command;

import accounts.model.ModifyType;
import accounts.model.Record;
import accounts.service.RecordManager;
import accounts.ui.ConsoleHelper;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;

import java.util.ArrayList;

public class RecordModifyCommand implements MenuCommand {
    private final RecordManager manager;
    private final ConsoleInput input;
    public RecordModifyCommand(RecordManager manager, ConsoleInput input) {
        this.manager = manager;
        this.input = input;
    }

    private boolean applyModification(int id, ModifyType field) {
        return switch (field) {
            case NAME -> manager.modifyRecordName(id, input.readLine("Please enter the new name: "));
            case PRICE -> manager.modifyRecordPrice(id, input.readPositiveBigDecimal("Please enter the new price: "));
            case TYPE -> manager.modifyRecordType(id, input.readRecordType());
            case DATE -> manager.modifyRecordDate(id, input.readDate("Please enter the new date (yyyy-MM-dd, or enter for today): "));
            case REMARK -> manager.modifyRecordRemark(id, input.readLine("Please enter the new remark: "));
        };
    }

    private void showModifierMenu(){
        System.out.printf("|| %-4s | %-10s ||\n", "CODE", "MODIFY");
        for (ModifyType type : ModifyType.values()){
            System.out.printf("|| %-4s | %-10s ||\n", type.getCode(), type.getDescription());
        }
    }

    private Integer selectRecordId(){
        ArrayList<Record> records = manager.getRecords();
        if (records.isEmpty()){
            System.out.println("No records found!");
            return null;
        }
        ConsoleHelper.printTable(records);
        while(true){
            int id = input.readInteger("Please enter the record id or enter \"-1\" to cancel: ");
            if (id == -1){
                System.out.println("Cancelled.");
                return null;
            }
            if (manager.getRecord(id) == null){
                System.out.println("Record not found, please try again.");
                continue;
            }
            return id;
        }
    }

    @Override
    public String getTitle(){
        return "Modify Record";
    }
    @Override
    public void execute() {
        Integer id = selectRecordId();
        if (id == null){
            return;
        }
        showModifierMenu();
        while(true){
            int option = input.readInteger("Please enter the modifier type or enter \"-1\" to cancel: ");
            if (option == -1){
                System.out.println("Cancelled.");
                return;
            }
            ModifyType field = ModifyType.findByCode(option);
            if (field == null){
                System.out.println("Invalid option, please try again.");
                continue;
            }
            if (applyModification(id, field)){
                ConsoleHelper.printSuccess("modified");
                if (manager.saveRecords()) {
                    ConsoleHelper.printSuccess("saved");
                } else {
                    ConsoleHelper.printFail("save");
                }
            }
            else{
                ConsoleHelper.printFail("modify");
            }
        }
    }
}
