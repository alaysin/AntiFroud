package antifraud.util;

public enum OperationEnum {
    LOCK("LOCK"),
    UNLOCK("UNLOCK");
    private final String value;
    public String getValue() {
        return value;
    }
    private OperationEnum(String value) {
        this.value = value;
    }
}
