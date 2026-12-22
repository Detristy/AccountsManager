package accounts.model;

public enum RecordType {
    INCOME(1,"Income"),
    FOOD(2,"Food"),
    TRANSPORT(3,"Transport"),
    SHOPPING(4,"Shopping"),
    OTHER(5,"Other");

    private final int code;
    private final String description;
    RecordType(int code, String description) {
        this.code = code;
        this.description = description;
    }
    public int getCode(){
        return this.code;
    }
    public String getDescription(){
        return this.description;
    }
    public static RecordType findByCode(int code){
        for (RecordType type : RecordType.values()){
            if (type.getCode()==code){
                return type;
            }
        }
        return null;
    }
}
