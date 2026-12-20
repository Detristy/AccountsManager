package Main;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * 控制台菜单类，负责所有的信息展示和用户交互。
 *
 * <p>对外展示的记录编号从 1 开始，业务校验与数据持久化统一委托给 {@link RecordManager} 处理。
 */
public class ConsoleMenu {
    ConsoleInput input = new ConsoleInput();
    RecordManager manager = new RecordManager();

    // 统一的操作结果提示（自动换行）
    private void printSuccess(String action){
        System.out.printf("Successfully %s!%n", action);
    }

    private void printFailure(String action){
        System.out.printf("Failed to %s!%n", action);
    }

    /**
     * 立即保存当前所有记录，并向用户反馈保存结果。
     */
    private void saveAndReport(){
        if (manager.saveRecords()){
            printSuccess("saved");
        }
        else{
            printFailure("save");
        }
    }

    /**
     * 展示记录列表并引导用户输入一个有效的展示编号。
     *
     * @return 合法的 1-based 记录编号；若列表为空或用户输入 -1 取消则返回 {@code null}
     */
    private Integer selectRecordId(){
        if (manager.getRecords().isEmpty()){
            System.out.println("No records found!");
            return null;
        }
        consoleDisplay();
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

    /**
     * 打印主菜单选项。
     */
    private void showMenu(){
        System.out.println("=======");
        System.out.println("1.Add New Record");
        System.out.println("2.Remove Old Record");
        System.out.println("3.Display All Records");
        System.out.println("4.Modify Record");
        System.out.println("5.Exit");
        System.out.println("=======");
    }

    /**
     * 打印可修改字段（{@link ModifyType}）可选代码表。
     */
    private void showModifierMenu(){
        System.out.printf("|| %-4s | %-10s ||\n",
                "CODE", "MODIFY");
        for (ModifyType type : ModifyType.values()){
            System.out.printf("|| %-4s | %-10s ||\n",
                    type.getCode(), type.getDescription());
        }
    }

    /**
     * 启动控制台主循环，根据用户输入分发到对应操作，输入 5 退出。
     */
    public void startMenu(){
        while(true){
            showMenu();
            int option = input.readInteger("Enter your choice: ");
            if (option == 1){
                consoleAddRecord();
            }
            else if (option == 2){
                consoleRemoveRecord();
            }
            else if (option == 3){
                consoleDisplay();
            }
            else if (option == 4){
                consoleModify();
            }
            else if (option == 5){
                return;
            }
            else{
                System.out.println("Invalid option, please try again.");
            }
        }
    }

    /**
     * 引导用户输入名称、金额、分类、日期及可选备注，新增记录并立即保存。
     */
    private void consoleAddRecord(){
        String name = input.readLine("Please enter the name: ");
        double price = input.readPositiveDouble("Please enter the price: ");
        RecordType type = input.readRecordType();
        LocalDate date = input.readDate("Please enter the date (yyyy-MM-dd, or enter for today): ");
        if (input.readConfirm("Do you want to add the remark? (Y/N): ")){
            String remark = input.readLine("Please enter the remark: ");
            manager.addRecord(name,price,type,remark,date);
            printSuccess("added");
        }
        else {
            manager.addRecord(name,price,type,date);
            printSuccess("added");
        }
        // 新增后实时落盘，防止异常退出丢失数据
        saveAndReport();
    }

    /**
     * 以表格形式展示所有记录；列表为空时输出提示并返回。
     */
    private void consoleDisplay(){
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

    /**
     * 按展示编号删除记录：先校验编号并二次确认，删除成功后立即保存。
     * 输入 -1 可取消并返回主菜单。
     */
    private void consoleRemoveRecord(){
        Integer id = selectRecordId();
        if (id == null){
            return;
        }
        if (input.readConfirm("Do you want to remove this record? (Y/N): ")){
            if (manager.deleteRecord(id)){
                printSuccess("deleted");
                saveAndReport();
            }
            else{
                printFailure("delete");
            }
        }
        else{
            System.out.println("Cancelled.");
        }
    }

    /**
     * 根据选定的字段枚举读取新值，并委托 {@link RecordManager} 更新对应记录。
     */
    private boolean applyModification(int id, ModifyType field) {
        return switch (field) {
            case NAME -> manager.modifyRecordName(id, input.readLine("Please enter the new name: "));
            case PRICE -> manager.modifyRecordPrice(id, input.readPositiveDouble("Please enter the new price: "));
            case TYPE -> manager.modifyRecordType(id, input.readRecordType());
            case DATE -> manager.modifyRecordDate(id, input.readDate("Please enter the new date (yyyy-MM-dd, or enter for today): "));
            case REMARK -> manager.modifyRecordRemark(id, input.readLine("Please enter the new remark: "));
        };
    }

    /**
     * 按展示编号修改已有记录，支持连续修改同一条记录的多个字段。
     * 输入 -1 可取消并返回主菜单。
     */
    private void consoleModify(){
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
                printSuccess("modified");
                saveAndReport();
            }
            else{
                printFailure("modify");
            }
        }
    }
}
