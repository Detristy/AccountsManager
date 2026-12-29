package accounts.storage;

import accounts.model.Record;
import java.util.ArrayList;

public interface RecordRepository {
    ArrayList<Record> loadRecords();
    boolean saveRecords(ArrayList<Record> records);
}