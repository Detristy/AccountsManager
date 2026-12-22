package Main;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.service.RecordManager;
import accounts.storage.RecordStorage;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;
import accounts.ui.command.RecordSortCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordSortCommandTest {

    @TempDir
    Path tmpPath;

    /**
     * 辅助获取控制台的输出内容
     * @param command
     * @return
     */
    private String runAndCaptureOutput(MenuCommand command) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            command.execute();
        } finally {
            System.setOut(originalOut); // 无论成功还是报错都恢复 System.out
        }
        return buffer.toString();
    }

    @Test
    public void sortByPrice(){
        RecordStorage storage = new RecordStorage(tmpPath.resolve("test.json").toString());
        RecordManager manager = new RecordManager(storage);

        //模拟用户输入
        ConsoleInput inputSimulator = new ConsoleInput(new Scanner("1\nA\n-1"));

        Record cheap = new Record("Tea", new BigDecimal("50.00"), RecordType.FOOD, LocalDate.of(2026, 12, 1));
        Record middle = new Record("Toy", new BigDecimal("10.00"), RecordType.SHOPPING, LocalDate.of(2026, 12, 2));
        Record expensive = new Record("Book", new BigDecimal("100.00"), RecordType.SHOPPING, LocalDate.of(2026, 12, 2));

        manager.addRecord(cheap);
        manager.addRecord(middle);
        manager.addRecord(expensive);

        RecordSortCommand command = new RecordSortCommand(manager,inputSimulator);

        String output = runAndCaptureOutput(command);

        int toyPosition = output.indexOf("Toy");
        int teaPosition = output.indexOf("Tea");
        int bookPosition = output.indexOf("Book");

        assertTrue(toyPosition < teaPosition
                && teaPosition < bookPosition,
                "It should be Toy->Tea->Book.");
        assertTrue(toyPosition != -1
                && teaPosition != -1
                && bookPosition != -1,
                "The output needs to include three records");
        assertEquals("Toy", manager.getRecords().get(1).getName(),
                "The original record cannot be modified.");
    }
}
