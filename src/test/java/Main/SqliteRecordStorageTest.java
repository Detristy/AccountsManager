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

    @Test
    void singleRowCrud() {
        String dbPath = tmpDir.resolve("crud.db").toString();
        SqliteRecordStorage storage = new SqliteRecordStorage(dbPath);

        // 1. Insert & generated id
        Record r1 = new Record("Lunch", new BigDecimal("32.50"), RecordType.FOOD, "noodles", LocalDate.of(2026, 12, 29));
        Record r2 = new Record("Bus", new BigDecimal("2.00"), RecordType.TRANSPORT, "line 1", LocalDate.of(2026, 12, 29));
        assertTrue(storage.insertRecord(r1));
        assertTrue(storage.insertRecord(r2));
        assertNotNull(r1.getId());
        assertNotNull(r2.getId());

        int r1OriginalId = r1.getId();

        // 2. Update (verify id does NOT change and remark updates)
        r1.setPrice(new BigDecimal("35.00"));
        r1.setRemark("noodles + egg");
        assertTrue(storage.updateRecord(r1));

        ArrayList<Record> afterUpdate = storage.loadRecords();
        assertEquals(2, afterUpdate.size());
        assertEquals(r1OriginalId, afterUpdate.get(0).getId());
        assertEquals(0, new BigDecimal("35.00").compareTo(afterUpdate.get(0).getPrice()));
        assertEquals("noodles + egg", afterUpdate.get(0).getRemark());

        // 3. Single delete (verify r2's id stays unchanged)
        int r2OriginalId = r2.getId();
        assertTrue(storage.deleteRecord(r1));
        ArrayList<Record> afterDelete = storage.loadRecords();
        assertEquals(1, afterDelete.size());
        assertEquals(r2OriginalId, afterDelete.get(0).getId());

        // 4. Batch delete
        assertTrue(storage.deleteRecord(afterDelete));
        assertTrue(storage.loadRecords().isEmpty());
    }
}