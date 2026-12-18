package Main;

public class Record {
    private String name;
    private double price;
    private int type;
    private String remark;
    public Record(){
        name = "Default";
        price = 0.0;
        type = 0;
        remark = "Default";
    }
    public Record(String name,double price,int type){
        this.name = name;
        this.price = price;
        this.type = type;
        remark = "Default";
    }
    public Record(String name,double price,int type,String remark){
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
    public int getType(){
        return type;
    }
    public void setType(int type){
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
                "|| %-4d | %-20s | %-6.2f | %-4d | %-20s ||",
                id, name, price, type, remark);
    }
}
