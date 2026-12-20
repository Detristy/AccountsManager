package Main;

import java.util.ArrayList;

public class DisplayRecordsCommand implements MenuCommand {
    private final RecordManager manager;
    public DisplayRecordsCommand(RecordManager manager) {
        this.manager = manager;
    }
    @Override
    public String getTitle(){
        return "Display All Records";
    }
    @Override
    public void execute() {
        ArrayList<Record> records = manager.getRecords();
        if (records.isEmpty()){
            System.out.println("No records found!");
            return;
        }
        System.out.printf("|| %-4s | %-20s | %-6s | %-10s | %-10s | %-20s ||\n",
                "ID", "NAME", "PRICE", "TYPE", "DATE", "REMARK");
        for (int i = 0; i<records.size(); i++){
            Record recAtI = records.get(i);
            // 使用 i + 1 作为从 1 开始的动态展示编号
            System.out.println(recAtI.toString(i+1));
        }
    }
}
