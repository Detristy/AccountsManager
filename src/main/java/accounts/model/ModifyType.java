package accounts.model;

public enum ModifyType {
    NAME(1, "Name"),
    PRICE(2, "Price"),
    TYPE(3, "Type"),
    DATE(4, "Date"),
    REMARK(5, "Remark");

    private final int code;
    private final String description;

    ModifyType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ModifyType findByCode(int code) {
        for (ModifyType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
