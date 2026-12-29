package accounts.service;

import accounts.storage.RecordRepository;
import accounts.storage.RecordStorage;
import accounts.model.Record;
import accounts.model.RecordType;
import accounts.storage.SqliteRecordStorage;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

public class RecordManager {
    private final ArrayList<accounts.model.Record> records;
    private final RecordRepository storage;

    public RecordManager() {
        Path dataDir = Paths.get(System.getProperty("user.home"), ".accounts-manager");
        Path dbPath = dataDir.resolve("accounts.db");
        boolean dbExists = Files.exists(dbPath);
        this.storage = new SqliteRecordStorage(dbPath.toString());
        this.records = storage.loadRecords();

        //若数据库不存在才从旧版 json 文件迁移数据
        //防止未更新的 json 文件污染数据库
        if (!dbExists) {
            ArrayList<Record> legacy = (new RecordStorage("data/records.json")).loadRecords();
            if (!legacy.isEmpty()){
                this.storage.saveRecords(legacy);
                this.records.addAll(storage.loadRecords());
            }
        }
    }

    public RecordManager(RecordRepository storage){
        this.storage = storage;
        this.records = storage.loadRecords();
    }

    /**
     * 接入数据库
     * 传入不同数据向数据库传入 Record
     * @param record
     * @return
     */
    public boolean addRecord(Record record){
        if (storage.supportsRowOperations() && !storage.insertRecord(record)){
            return false;
        }
        records.add(record);
        return true;
    }
    public boolean addRecord(String name, BigDecimal price, RecordType type, LocalDate date){
        Record record = new Record(name,price,type,date);
        return addRecord(record);
    }
    public boolean addRecord(String name,BigDecimal price,RecordType type,String remark,LocalDate date){
        Record record = new Record(name,price,type,remark,date);
        return addRecord(record);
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

    /**
     * 接入数据库
     * 删除数据，根据传入不同的类型选择不同的删除方式
     * @param targets
     * @return
     */
    public boolean deleteRecord(Collection<Record> targets){
        if (storage.supportsRowOperations() && !storage.deleteRecord(targets)){
            return false;
        }
        return records.removeAll(targets);
    }
    public boolean deleteRecord(int id){
        Record target = getRecord(id);
        if (target == null){
            return false;
        }
        return deleteRecord(target);
    }
    public boolean deleteRecord(Record record){
        if (storage.supportsRowOperations() && !storage.deleteRecord(record)){
            return false;
        }
        return records.remove(record);
    }

    public boolean updateRecord(Record record){
        if (storage.supportsRowOperations()){
            return storage.updateRecord(record);
        }
        return true;
    }

    public boolean saveRecords(){
        if (storage.supportsRowOperations()){
            return true;
        }
        return storage.saveRecords(records);
    }

    /**
     * 修改 Record 信息
     * 如果能成功在数据库更新，则返回 true
     */
    public boolean modifyRecordName(int id, String name) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setName(name);
        return updateRecord(record);
    }

    public boolean modifyRecordPrice(int id, BigDecimal price) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setPrice(price);
        return updateRecord(record);
    }

    public boolean modifyRecordType(int id, RecordType type) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setType(type);
        return updateRecord(record);
    }

    public boolean modifyRecordDate(int id, LocalDate date) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setDate(date);
        return updateRecord(record);
    }

    public boolean modifyRecordRemark(int id, String remark) {
        accounts.model.Record record = getRecord(id);
        if (record == null) {
            return false;
        }
        record.setRemark(remark);
        return updateRecord(record);
    }

    /**
     * 筛选 Record
     * ByType：筛选类型
     * ByMonth：筛选月份
     * @param targetType
     * @return
     */
    public ArrayList<Record> getRecordsByType(RecordType targetType){
        ArrayList<accounts.model.Record> filteredRecords = new ArrayList<accounts.model.Record>();
        for (accounts.model.Record record : records){
            if (record.getType() == targetType){
                filteredRecords.add(record);
            }
        }
        return filteredRecords;
    }

    public ArrayList<Record> getRecordsByMonth(YearMonth Month){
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

    /**
     * 计算余额 和 按照给定的 Records 计算余额
     * @return
     */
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
