package Main;

import java.util.ArrayList;

public class RecordFilterCommand implements MenuCommand{
    private final RecordManager manager;
    private final ConsoleInput input;
    public RecordFilterCommand(RecordManager manager, ConsoleInput input){
        this.manager = manager;
        this.input = input;
    }
    @Override
    public String getTitle(){
        return "Filter Record";
    }
    @Override
    public void execute(){
        RecordType type = input.readRecordType();
        ArrayList<Record> filteredRecords = manager.getRecordsByType(type);
        ConsoleHelper.printTable(filteredRecords);
    }
}
