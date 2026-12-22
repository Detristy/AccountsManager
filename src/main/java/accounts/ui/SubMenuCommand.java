package accounts.ui;

import java.util.List;

public class SubMenuCommand implements MenuCommand {
    private final String title;
    private final ConsoleInput input;
    private final List<MenuCommand> subMenuCommands;

    public SubMenuCommand(String title, ConsoleInput input, List<MenuCommand> subMenuCommands) {
        this.title = title;
        this.input = input;
        this.subMenuCommands = subMenuCommands;
    }

    private void showSubMenu(){
        System.out.println("=== " + title + " ===");
        for (int i = 0 ; i < subMenuCommands.size(); i++){
            System.out.println((i+1) + "." + subMenuCommands.get(i).getTitle());
        }
        System.out.println((subMenuCommands.size()+1) + ".Back");
        System.out.println("=======");
    }

    @Override
    public String getTitle(){
        return title;
    }
    @Override
    public void execute() {
        while(true){
            showSubMenu();
            int option = input.readInteger("Enter your choice: ");
            if (option == subMenuCommands.size()+1){
                return;
            }
            if (option >= 1 && option <= subMenuCommands.size()){
                subMenuCommands.get(option-1).execute();
            }
            else{
                System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
