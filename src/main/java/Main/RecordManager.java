package Main;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;

public class RecordManager {
    RecordStorage storage;
    private final ArrayList<Record> records;

    public RecordManager() {
        storage = new RecordStorage("data/records.json");
        records = storage.loadRecords();
    }
    public RecordManager(RecordStorage storage){
        this.storage = storage;
        records = storage.loadRecords();
    }

    public void addRecord(Record record){
        records.add(record);
    }
    public void addRecord(String name, BigDecimal price, RecordType type, LocalDate date){
        Record record = new Record(name,price,type,date);
        records.add(record);
    }
    public void addRecord(String name,BigDecimal price,RecordType type,String remark,LocalDate date){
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

    public boolean modifyRecordPrice(int id, BigDecimal price) {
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

    public ArrayList<Record> getRecordsByType(RecordType targetType){
        ArrayList<Record> filteredRecords = new ArrayList<Record>();
        for (Record record : records){
            if (record.getType() == targetType){
                filteredRecords.add(record);
            }
        }
        return filteredRecords;
    }

    public ArrayList<Record> getRecordsByMonth(YearMonth Month){
        ArrayList<Record> monthlyRecords = new ArrayList<Record>();
        for (Record record : records){
            if (YearMonth.from(record.getDate()).equals(Month)){
                monthlyRecords.add(record);
            }
        }
        return monthlyRecords;
    }

    /**
     * 自定义排序功能，通过传入一个 comparator 实现
     * 对接 RecordSortCommand
     */
    public ArrayList<Record> getSortedRecords(Comparator<Record> comparator){
        ArrayList<Record> sortedRecords = new ArrayList<Record>(records);
        sortedRecords.sort(comparator);
        return sortedRecords;
    }
}
