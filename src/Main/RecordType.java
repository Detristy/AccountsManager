package Main;

public enum RecordType {
    FOOD(1,"Food"),
    TRANSPORT(2,"Transport"),
    SHOPPING(3,"Shopping"),
    OTHER(4,"Other");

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
