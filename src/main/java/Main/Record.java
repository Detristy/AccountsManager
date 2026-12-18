package Main;

public class Record {
    private String name;
    private double price;
    private RecordType type;
    private String remark;
    public Record(){
        name = "Default";
        price = 0.0;
        type = RecordType.OTHER;
        remark = "Default";
    }
    public Record(String name,double price,RecordType type){
        this.name = name;
        this.price = price;
        this.type = type;
        remark = "Default";
    }
    public Record(String name,double price,RecordType type,String remark){
        this(name,price,type);
        this.remark = remark;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price){
        this.price = price;
    }
    public RecordType getType(){
        return type;
    }
    public void setType(RecordType type){
        this.type = type;
    }
    public String getRemark(){
        return remark;
    }
    public void setRemark(String remark){
        this.remark = remark;
    }
    public String toString(int id){
        return String.format(
                "|| %-4d | %-20s | %-6.2f | %-10s | %-20s ||",
                id, name, price, type, remark);
    }
}
