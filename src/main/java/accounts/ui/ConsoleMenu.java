package accounts.ui;

import accounts.service.RecordManager;
import accounts.ui.command.*;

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

    /**
     * 目录架构：
     * 记录（Record）-> 添加（Add）/删除（Delete）/修改（Modify）/展示（Display）
     * 数据处理（Query）-> 排序（Sort）/筛选（Filter）
     * 数据查询（Statistics) -> 余额查询（Balance）/按月查询余额（Monthly）
     * 退出（Exit）
     */
    public ConsoleMenu(){
        menuCommands.add(new SubMenuCommand("Record",input,List.of(
                new RecordAddCommand(manager,input),
                new RecordRemoveCommand(manager,input),
                new RecordModifyCommand(manager,input),
                new RecordsDisplayCommand(manager)
        )));
        menuCommands.add(new SubMenuCommand("Query",input,List.of(
                new RecordSortCommand(manager,input),
                new RecordFilterCommand(manager,input)
        )));
        menuCommands.add(new SubMenuCommand("Statistics",input,List.of(
                new RecordsBalanceCommand(manager),
                new RecordGetMonthlyCommand(manager,input)
        )));
    }

    /**
     * 打印主菜单选项。
     */
    private void showMenu(){
        System.out.println("==== MAIN MENU ====");
        for (int i = 0 ; i < menuCommands.size(); i++){
            System.out.println((i+1) + "." + menuCommands.get(i).getTitle());
        }
        System.out.println((menuCommands.size()+1) + ".Exit");
        System.out.println("===================");
    }

    /**
     * 启动控制台主循环，根据用户输入分发到对应操作，输入最后一个数字退出。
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
