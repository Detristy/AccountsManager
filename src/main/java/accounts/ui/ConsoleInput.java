package accounts.ui;

import accounts.model.RecordType;
import accounts.model.SortField;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;
    public ConsoleInput(){
        scanner = new Scanner(System.in);
    }
    public ConsoleInput(Scanner scanner){
        this.scanner = scanner;
    }
    public String readLine(String prompt){
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * 读取整数并判断用户输入
     * @param prompt
     * @return
     */
    public int readInteger(String prompt){
        while(true){
            String input = readLine(prompt);
            try{
                return Integer.parseInt(input);
            }
            catch(NumberFormatException e){
                System.out.println("Invalid input. Please try again.");
            }
        }
    }

    /**
     * 读取日期并判断用户输入是否符合要求
     *
     * 如果用户不输入（直接 Enter）则返回当天日期
     */
    public LocalDate readDate(String prompt){
        while(true){
            String input = readLine(prompt);
            if(input.isEmpty()){
                return LocalDate.now();
            }
            try{
                return LocalDate.parse(input);
            }
            catch (DateTimeParseException e){
                System.out.println("Invalid input. Please use yyyy-MM-dd (e.g. 2026-12-20), or press Enter for today.");
            }
        }
    }

    /**
     * 读取月份并判断用户输入是否符合要求
     *
     * 如果用户不输入（直接 Enter）则返回当天日期
     */
    public YearMonth readYearMonth(String prompt){
        while(true){
            String input = readLine(prompt);
            if(input.isEmpty()){
                return YearMonth.now();
            }
            try{
                return YearMonth.parse(input);
            }
            catch (DateTimeParseException e){
                System.out.println("Invalid input. Please use yyyy-MM (e.g. 2026-12), or press Enter for this month.");
            }
        }
    }

    /**
     * 读取 BigDecimal 并判断是否符合 Positive 的要求
     */
    public BigDecimal readPositiveBigDecimal(String prompt){
        while(true){
            String input = readLine(prompt);
            try{
                BigDecimal value = new BigDecimal(input);
                if (value.compareTo(BigDecimal.ZERO) < 0){
                    System.out.println("Input cannot be negative or invalid. Please try again.");
                    continue;
                }
                return value;
            }
            catch(NumberFormatException e){
                System.out.println("Invalid input. Please try again.");
            }
        }
    }

    /**
     * 读取确认信息，仅允许输入 Y 或 N，不区分大小写
     */
    public boolean readConfirm(String prompt){
        while(true){
            String input = readLine(prompt);
            if (input.equalsIgnoreCase("Y")){
                return true;
            }
            else if(input.equalsIgnoreCase("N")){
                return false;
            }
            else{
                System.out.println("Invalid input. Please try again.");
            }
        }
    }

    /**
     * 读取记录的类型，通过 readInteger 获取类型对应的 code
     */
    public RecordType readRecordType(){
        System.out.println("|| CODE | DESCRIPTION ||");
        for(RecordType type : RecordType.values()){
            System.out.printf("|| %-4d | %-11s ||\n",type.getCode(),type.getDescription());
        }
        while(true){
            int input = readInteger("Please enter a type code: ");
            RecordType type = RecordType.findByCode(input);
            if (type != null){
                return type;
            }
            System.out.println("Invalid input. Please try again.");
        }
    }

    /**
     * 读取排序的类型，通过 readInteger 获取类型对应的 code
     */
    public SortField readSortField(){
        System.out.println("|| CODE | DESCRIPTION ||");
        for(SortField field : SortField.values()){
            System.out.printf("|| %-4d | %-11s ||\n",field.getCode(),field.getDescription());
        }
        while(true){
            int input = readInteger("Select next field or -1 to sort");
            if (input == -1){
                return null;
            }
            SortField field = SortField.findByCode(input);
            if (field != null){
                return field;
            }
            System.out.println("Invalid input. Please try again.");
        }
    }
}
