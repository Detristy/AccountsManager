package accounts.ui.command;

import accounts.model.Record;
import accounts.service.RecordManager;
import accounts.ui.ConsoleHelper;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;

import java.util.ArrayList;

public class RecordRemoveCommand implements MenuCommand {
    private final RecordManager manager;
    private final ConsoleInput input;
    public RecordRemoveCommand(RecordManager manager, ConsoleInput input) {
        this.manager = manager;
        this.input = input;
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
    public String getTitle() {
        return "Remove Record";
    }
    @Override
    public void execute() {
        Integer id = selectRecordId();
        if (id == null){
            return;
        }
        if (input.readConfirm("Do you want to remove this record? (Y/N): ")){
            if (manager.deleteRecord(id)){
                ConsoleHelper.printSuccess("deleted");
                ConsoleHelper.saveAndReport(manager);
            }
            else{
                ConsoleHelper.printFail("delete");
            }
        }
        else{
            System.out.println("Cancelled.");
        }
    }
}
