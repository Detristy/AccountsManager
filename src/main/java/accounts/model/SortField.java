package accounts.model;

import java.util.Comparator;

public enum SortField {
    PRICE(1,"Price"),
    TYPE(2,"Type"),
    DATE(3,"Date"),
    NAME(4,"Name");

    private final int code;
    private final String description;

    SortField(int code, String description){
        this.code = code;
        this.description = description;
    }

    public int getCode(){
        return code;
    }
    public String getDescription(){
        return description;
    }

    public static SortField findByCode(int code) {
        for (SortField type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }

    public Comparator<Record> toComparator(boolean isDescend){
        Comparator<Record> comparator = switch (this){
            case PRICE -> Comparator.comparing(Record::getPrice);
            case TYPE -> Comparator.comparing(r -> r.getType().getCode());
            case DATE -> Comparator.comparing(Record::getDate);
            case NAME -> Comparator.comparing(Record::getName, String.CASE_INSENSITIVE_ORDER);
        };
        return isDescend ? comparator.reversed() : comparator;
    }
}
