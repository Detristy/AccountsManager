package Main;

public class RemoveRecordCommand implements MenuCommand {
    private final RecordManager manager;
    private final ConsoleInput input;
    private final DisplayRecordsCommand display;
    public RemoveRecordCommand(RecordManager manager, ConsoleInput input, DisplayRecordsCommand display) {
        this.manager = manager;
        this.input = input;
        this.display = display;
    }
    private Integer selectRecordId(){
        if (manager.getRecords().isEmpty()){
            System.out.println("No records found!");
            return null;
        }
        display.execute();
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
                System.out.println("Successfully deleted!");
                if (manager.saveRecords()) {
                    System.out.println("Successfully saved!");
                } else {
                    System.out.println("Failed to save!");
                }
            }
            else{
                System.out.println("Failed to delete!");
            }
        }
        else{
            System.out.println("Cancelled.");
        }
    }
}
