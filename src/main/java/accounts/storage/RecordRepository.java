package accounts.storage;

import accounts.model.Record;
import java.util.ArrayList;
import java.util.Collection;

public interface RecordRepository {
    ArrayList<Record> loadRecords();
    boolean saveRecords(ArrayList<Record> records);

    default boolean supportsRowOperations(){
        return false;
    }
    default boolean insertRecord(Record record){
        return false;
    }
    default boolean updateRecord(Record record){
        return false;
    }
    default boolean deleteRecord(Record record){
        return false;
    }
    default boolean deleteRecord(Collection<Record> records){
        return false;
    }
}