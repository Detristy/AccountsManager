package Main;

import java.util.ArrayList;

public class RecordManager {
    private ArrayList<Record> records;
    public RecordManager() {
        records = new ArrayList<Record>();
    }
    public void addRecord(String name,double price,RecordType type){
        Record record = new Record(name,price,type);
        records.add(record);
    }
    public void addRecord(String name,double price,RecordType type,String remark){
        Record record = new Record(name,price,type,remark);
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
}
