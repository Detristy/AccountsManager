package accounts.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Record {
    private Integer id;
    private String name;
    private BigDecimal price;
    private RecordType type;
    private String remark;
    private LocalDate date;

    public Record(){
        name = "Default";
        price = new BigDecimal("0.0");
        type = RecordType.OTHER;
        remark = "Default";
        date = LocalDate.now();
    }
    public Record(String name,BigDecimal price,RecordType type,LocalDate date){
        this.name = name;
        this.price = price;
        this.type = type;
        remark = "Default";
        this.date = date;
    }
    public Record(String name,BigDecimal price,RecordType type,String remark,LocalDate date){
        this(name,price,type,date);
        this.remark = remark;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id){
        this.id = id;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price){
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

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date){
        this.date = date;
    }

    public String toString(int id){
        return String.format(
                "|| %-4d | %-20s | %-10.2f | %-10s | %-10s | %-20s ||",
                id, name, price, type, date, remark);
    }
}
