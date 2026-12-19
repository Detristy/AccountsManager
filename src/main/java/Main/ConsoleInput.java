package Main;

import java.time.LocalDate;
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
    public double readPositiveDouble(String prompt){
        while(true){
            String input = readLine(prompt);
            try{
                double value = Double.parseDouble(input);
                if (Double.isInfinite(value) || Double.isNaN(value) || value < 0){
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
}
