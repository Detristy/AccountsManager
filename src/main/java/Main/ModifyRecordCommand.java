package Main;

import java.math.BigDecimal;

public class ModifyRecordCommand implements MenuCommand{
    private final RecordManager manager;
    private final ConsoleInput input;
    private final DisplayRecordsCommand display;
    public ModifyRecordCommand(RecordManager manager, ConsoleInput input, DisplayRecordsCommand display) {
        this.manager = manager;
        this.input = input;
        this.display = display;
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
                System.out.println("Successfully modified!");
                if (manager.saveRecords()) {
                    System.out.println("Successfully saved!");
                } else {
                    System.out.println("Failed to save!");
                }
            }
            else{
                System.out.println("Failed to modify!");
            }
        }
    }
}
