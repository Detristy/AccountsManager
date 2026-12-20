package Main;

import java.util.List;

public class ConsoleHelper {

    /**
     * 打印成功和失败信息
     */
    public static void printSuccess(String message) {
        System.out.printf("Successfully %s!\n",message);
    }
    public static void printFail(String message) {
        System.out.printf("Failed to %s!\n",message);
    }

    /**
     * 进行指定List的输出
     * 除普通Display外，对于排序或筛选后的List仍然可以使用
     */
    public static void printTable(List<Record> records) {
        if (records.isEmpty()){
            System.out.println("No records found!");
            return;
        }
        System.out.printf("|| %-4s | %-20s | %-10s | %-10s | %-10s | %-20s ||\n",
                "ID", "NAME", "PRICE", "TYPE", "DATE", "REMARK");
        for (int i = 0; i<records.size(); i++){
            Record recAtI = records.get(i);
            // 使用 i + 1 作为从 1 开始的动态展示编号
            System.out.println(recAtI.toString(i+1));
        }
    }

    /**
     * 保存校验
     */
    public static void saveAndReport(RecordManager manager) {
        if (manager.saveRecords()) {
            ConsoleHelper.printSuccess("saved");
        } else {
            ConsoleHelper.printFail("save");
        }
    }
}
