package Main;

import accounts.model.RecordType;
import accounts.service.RecordManager;
import accounts.storage.RecordStorage;
import accounts.ui.ConsoleInput;
import accounts.ui.MenuCommand;
import accounts.ui.command.RecordGetMonthlyCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class RecordGetMonthlyCommandTest {
    @TempDir
    Path tmpPath;

    private RecordManager manager;

    @BeforeEach
    void setUp(){
        RecordStorage storage = new RecordStorage(tmpPath.resolve("test.json").toString());
        manager = new RecordManager(storage);
        manager.addRecord("Salary", new BigDecimal("1000.00"), RecordType.INCOME, LocalDate.of(2026, 12, 1));
        manager.addRecord("Lunch", new BigDecimal("25.50"), RecordType.FOOD, LocalDate.of(2026, 12, 10));
        manager.addRecord("Rent", new BigDecimal("500.00"), RecordType.OTHER, LocalDate.of(2026, 11, 20));
    }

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
    public void queryMonth(){
        ConsoleInput fakeInput = new ConsoleInput(new Scanner("2026-12\n"));
        RecordGetMonthlyCommand command = new RecordGetMonthlyCommand(manager, fakeInput);
        String output = runAndCaptureOutput(command);

        assertAll(
                () -> assertTrue(output.contains("Salary"),"Output should contain Salary"),
                () -> assertTrue(output.contains("Lunch"),"Output should contain Lunch"),
                () -> assertFalse(output.contains("Rent"),"Output should not contain Rent"),
                () -> assertTrue(output.contains("974.50"),"Output should contain the balance.")
        );
    }

    @Test
    public void queryEmptyMonth(){
        ConsoleInput fakeInput = new ConsoleInput(new Scanner("2026-10\n"));
        RecordGetMonthlyCommand command = new RecordGetMonthlyCommand(manager, fakeInput);
        String output = runAndCaptureOutput(command);

        assertAll(
                () -> assertTrue(output.contains("No records found for this month!"),"2026-10 is empty.")
        );
    }

    @Test
    public void queryFailedAndRetrySuccessfully(){
        ConsoleInput fakeInput = new ConsoleInput(new Scanner("2026-13\n2026-12\n"));
        RecordGetMonthlyCommand command = new RecordGetMonthlyCommand(manager, fakeInput);
        String output = runAndCaptureOutput(command);

        assertAll(
                () -> assertTrue(output.contains("Invalid"),"Month 13 is invalid."),
                () -> assertTrue(output.contains("Salary"),"Output should contain Salary"),
                () -> assertTrue(output.contains("Lunch"),"Output should contain Lunch"),
                () -> assertFalse(output.contains("Rent"),"Output should not contain Rent"),
                () -> assertTrue(output.contains("974.50"),"Output should contain the balance.")
        );
    }
}