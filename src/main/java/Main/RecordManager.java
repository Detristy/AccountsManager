package Main;

import java.time.LocalDate;
import java.util.ArrayList;

public class RecordManager {
    RecordStorage storage;
    private final ArrayList<Record> records;

    public RecordManager() {
        storage = new RecordStorage("data/records.json");
        records = storage.loadRecords();
    }

    public void addRecord(String name, double price, RecordType type, LocalDate date){
        Record record = new Record(name,price,type,date);
        records.add(record);
    }
    public void addRecord(String name,double price,RecordType type,String remark,LocalDate date){
        Record record = new Record(name,price,type,remark,date);
        records.add(record);
    }

    public ArrayList<Record> getRecords(){
        return records;
    }

    public Record getRecord(int id){
        int idx = id-1;
        if (idx < 0 || idx >= records.size())
            return null;
        return records.get(idx);
    }

    public boolean deleteRecord(int id){
        int idx = id-1;
        if(idx < 0 || idx >= records.size()){
            return false;
        }
        records.remove(idx);
        return true;
    }

    public boolean saveRecords(){
        return storage.saveRecordsToFile(records);
    }

    public boolean modifyRecordName(int id, String name) {
        Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setName(name);
        return true;
    }

    public boolean modifyRecordPrice(int id, double price) {
        Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setPrice(price);
        return true;
    }

    public boolean modifyRecordType(int id, RecordType type) {
        Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setType(type);
        return true;
    }

    public boolean modifyRecordDate(int id, LocalDate date) {
        Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setDate(date);
        return true;
    }

    public boolean modifyRecordRemark(int id, String remark) {
        Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setRemark(remark);
        return true;
    }
}
