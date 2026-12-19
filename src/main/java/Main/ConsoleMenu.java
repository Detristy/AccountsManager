package Main;

import java.time.LocalDate;
import java.util.ArrayList;

public class ConsoleMenu {
    ConsoleInput input = new ConsoleInput();
    RecordManager manager = new RecordManager();
    private void showMenu(){
        System.out.println("=======");
        System.out.println("1.Add New Record");
        System.out.println("2.Remove Old Record");
        System.out.println("3.Display All Records");
        System.out.println("4.Exit");
        System.out.println("=======");
    }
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
                return;
            }
            else{
                System.out.println("Invalid option");
            }
        }
    }
    private void consoleAddRecord(){
        String name = input.readLine("Please enter the name: ");
        double price = input.readPositiveDouble("Please enter the price: ");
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
        if (manager.saveRecords()){
            System.out.println("Successfully saved!");
        }
        else{
            System.out.println("Failed to save!");
        }
    }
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
            System.out.println(recAtI.toString(i+1));
        }
    }
    private void consoleRemoveRecord(){
        consoleDisplay();
        ArrayList<Record> records = manager.getRecords();
        if (records.isEmpty()){
            return;
        }
        while(true){
            int id = input.readInteger("Please enter the record id or enter \"-1\" to cancel: ");
            if (id == -1){
                return;
            }
            if(manager.getRecord(id) == null){
                System.out.println("Record not found, please try again: ");
            }
            else{
                if(input.readConfirm("Do you want to remove this record? (Y/N): ")){
                    if (manager.deleteRecord(id)){
                        System.out.println("Successfully removed!");
                        if (manager.saveRecords()){
                            System.out.println("Successfully saved!");
                        }
                        else{
                            System.out.println("Failed to save!");
                        }
                        return;
                    }
                }
                else {
                    System.out.println("Cancelled!");
                    return;
                }
            }
        }
    }
}
