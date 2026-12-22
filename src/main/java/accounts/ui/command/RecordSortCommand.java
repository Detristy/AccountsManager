package accounts.ui.command;

import accounts.model.Record;
import accounts.model.SortField;
import accounts.service.RecordManager;
import accounts.ui.ConsoleHelper;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;

import java.util.Comparator;
import java.util.HashSet;

public class RecordSortCommand implements MenuCommand {
    private final RecordManager manager;
    private final ConsoleInput input;
    public RecordSortCommand(RecordManager manager, ConsoleInput input){
        this.manager = manager;
        this.input = input;
    }
    @Override
    public String getTitle(){
        return "Sort";
    }
    @Override
    public void execute() {
        HashSet<SortField> fieldHashSet = new HashSet<SortField>();
        Comparator<accounts.model.Record> combined = null;
        while (true){
            SortField field = input.readSortField();
            if (field == null){
                break;
            }

            if (fieldHashSet.contains(field)){
                System.out.println("You have already chosen this field! Please try again.");
                continue;
            }
            fieldHashSet.add(field);
            boolean isDescending;
            while(true){
                System.out.println("A: Ascending Order");
                System.out.println("B: Descending Order");
                String option = input.readLine("Please choose an option: ");
                if (option.equalsIgnoreCase("B")){
                    isDescending = true;
                    break;
                }
                else if (option.equalsIgnoreCase("A")){
                    isDescending = false;
                    break;
                }
                else{
                    System.out.println("Invalid input. Please try again.");
                }
            }
            Comparator<Record> comparator = field.toComparator(isDescending);
            if (combined == null){
                combined = comparator;
            }
            else{
                combined = combined.thenComparing(comparator);
            }
            if (fieldHashSet.size() == SortField.values().length) {
                break;
            }
        }
        if(combined == null){
            System.out.println("Cancelled.");
            return;
        }
        ConsoleHelper.printTable(manager.getSortedRecords(combined));
    }
}
