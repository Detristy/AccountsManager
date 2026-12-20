package Main;

import java.util.ArrayList;
import java.util.List;

/**
 * 控制台菜单类，负责所有的信息展示和用户交互。
 *
 * <p>对外展示的记录编号从 1 开始，业务校验与数据持久化统一委托给 {@link RecordManager} 处理。
 */
public class ConsoleMenu {
    private final ConsoleInput input = new ConsoleInput();
    private final RecordManager manager = new RecordManager();
    private final List<MenuCommand> menuCommands = new ArrayList<>();
    private final DisplayRecordsCommand display = new DisplayRecordsCommand(manager);

    public ConsoleMenu(){
        menuCommands.add(new AddRecordCommand(manager,input));
        menuCommands.add(new RemoveRecordCommand(manager,input,display));
        menuCommands.add(new ModifyRecordCommand(manager,input,display));
        menuCommands.add(new RecordsPriceSumCommand(manager));
        menuCommands.add(display);
    }

    /**
     * 打印主菜单选项。
     */
    private void showMenu(){
        System.out.println("=======");
        for (int i = 0 ; i < menuCommands.size(); i++){
            System.out.println((i+1) + "." + menuCommands.get(i).getTitle());
        }
        System.out.println((menuCommands.size()+1) + ".Exit");
        System.out.println("=======");
    }

    /**
     * 启动控制台主循环，根据用户输入分发到对应操作，输入 6 退出。
     */
    public void startMenu(){
        while(true){
            showMenu();
            int option = input.readInteger("Enter your choice: ");
            if (option == menuCommands.size()+1){
                return;
            }
            if (option < 1 || option > menuCommands.size()){
                System.out.println("Invalid choice.");
            }
            else{
                menuCommands.get(option-1).execute();
            }
        }
    }
}
