package Main;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.storage.SqliteRecordStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SqliteRecordStorageTest {
    @TempDir
    Path tmpDir;

    @Test
    void saveAndLoadRoundTrip() {
        String dbPath = tmpDir.resolve("test.db").toString();
        SqliteRecordStorage storage = new SqliteRecordStorage(dbPath);

        ArrayList<Record> toSave = new ArrayList<>();
        toSave.add(new Record("Tom's Coffee", new BigDecimal("25.50"), RecordType.FOOD, "含单引号和中文", LocalDate.of(2026, 12, 29)));
        toSave.add(new Record("Salary", new BigDecimal("6500.00"), RecordType.INCOME, "Payroll", LocalDate.of(2026, 12, 1)));

        assertTrue(storage.saveRecords(toSave));

        ArrayList<Record> loaded = storage.loadRecords();
        assertEquals(2, loaded.size());

        Record first = loaded.get(0);
        assertAll(
                () -> assertEquals("Tom's Coffee", first.getName()),
                () -> assertEquals(0, new BigDecimal("25.50").compareTo(first.getPrice())),
                () -> assertEquals(RecordType.FOOD, first.getType()),
                () -> assertEquals(LocalDate.of(2026, 12, 29), first.getDate()),
                () -> assertEquals("含单引号和中文", first.getRemark())
        );
    }
}