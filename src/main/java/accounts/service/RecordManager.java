package accounts.service;

import accounts.storage.RecordRepository;
import accounts.storage.RecordStorage;
import accounts.model.Record;
import accounts.model.RecordType;
import accounts.storage.SqliteRecordStorage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

public class RecordManager {
    private final ArrayList<accounts.model.Record> records;
    private final RecordRepository storage;

    public RecordManager() {
        this.storage = new SqliteRecordStorage("data/accounts.db");
        this.records = storage.loadRecords();

        if (this.records.isEmpty()){
            ArrayList<Record> legacy = (new RecordStorage("data/records.json")).loadRecords();
            this.records.addAll(legacy);
            this.storage.saveRecords(legacy);
        }
    }

    public RecordManager(RecordRepository storage){
        this.storage = storage;
        this.records = storage.loadRecords();
    }

    public void addRecord(accounts.model.Record record){
        records.add(record);
    }
    public void addRecord(String name, BigDecimal price, RecordType type, LocalDate date){
        accounts.model.Record record = new accounts.model.Record(name,price,type,date);
        records.add(record);
    }
    public void addRecord(String name,BigDecimal price,RecordType type,String remark,LocalDate date){
        accounts.model.Record record = new accounts.model.Record(name,price,type,remark,date);
        records.add(record);
    }

    public ArrayList<accounts.model.Record> getRecords(){
        return records;
    }

    public accounts.model.Record getRecord(int id){
        int idx = id-1;
        if (idx < 0 || idx >= records.size())
            return null;
        return records.get(idx);
    }

    public boolean deleteRecord(Collection<Record> targets){
        return records.removeAll(targets);
    }

    public boolean deleteRecord(int id){
        int idx = id-1;
        if(idx < 0 || idx >= records.size()){
            return false;
        }
        records.remove(idx);
        return true;
    }

    public boolean deleteRecord(Record record){
        return records.remove(record);
    }

    public boolean saveRecords(){
        return storage.saveRecords(records);
    }

    public boolean modifyRecordName(int id, String name) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setName(name);
        return true;
    }

    public boolean modifyRecordPrice(int id, BigDecimal price) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setPrice(price);
        return true;
    }

    public boolean modifyRecordType(int id, RecordType type) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setType(type);
        return true;
    }

    public boolean modifyRecordDate(int id, LocalDate date) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setDate(date);
        return true;
    }

    public boolean modifyRecordRemark(int id, String remark) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setRemark(remark);
        return true;
    }

    public ArrayList<accounts.model.Record> getRecordsByType(RecordType targetType){
        ArrayList<accounts.model.Record> filteredRecords = new ArrayList<accounts.model.Record>();
        for (accounts.model.Record record : records){
            if (record.getType() == targetType){
                filteredRecords.add(record);
            }
        }
        return filteredRecords;
    }

    public ArrayList<accounts.model.Record> getRecordsByMonth(YearMonth Month){
        ArrayList<accounts.model.Record> monthlyRecords = new ArrayList<accounts.model.Record>();
        for (accounts.model.Record record : records){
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
    public ArrayList<accounts.model.Record> getSortedRecords(Comparator<accounts.model.Record> comparator){
        ArrayList<accounts.model.Record> sortedRecords = new ArrayList<Record>(records);
        sortedRecords.sort(comparator);
        return sortedRecords;
    }

    public BigDecimal calculateBalance(){
        BigDecimal balance = BigDecimal.ZERO;
        for (Record record : records){
            if (record.getType() == RecordType.INCOME){
                balance = balance.add(record.getPrice());
            }
            else{
                balance = balance.subtract(record.getPrice());
            }
        }
        return balance;
    }

    public BigDecimal calculateBalance(ArrayList<accounts.model.Record> records){
        BigDecimal balance = BigDecimal.ZERO;
        for (Record record : records){
            if (record.getType() == RecordType.INCOME){
                balance = balance.add(record.getPrice());
            }
            else{
                balance = balance.subtract(record.getPrice());
            }
        }
        return balance;
    }
}
