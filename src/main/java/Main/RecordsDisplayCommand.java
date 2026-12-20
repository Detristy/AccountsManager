package Main;

import java.util.ArrayList;

public class RecordsDisplayCommand implements MenuCommand {
    private final RecordManager manager;
    public RecordsDisplayCommand(RecordManager manager) {
        this.manager = manager;
    }
    @Override
    public String getTitle(){
        return "Display All Records";
    }
    @Override
    public void execute() {
        ArrayList<Record> records = manager.getRecords();
        ConsoleHelper.printTable(records);
    }
}
