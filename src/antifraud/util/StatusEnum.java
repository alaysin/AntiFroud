package antifraud.util;

public enum StatusEnum {

    ALLOWED("ALLOWED"),
    MANUAL_PROCESSING("MANUAL_PROCESSING"),
    PROHIBITED("PROHIBITED"),
    DELETED("Deleted successfully!");

    String value;
    StatusEnum(String value) {
        this.value = value;
    }
    public String getValue() {
        return  value;
    }

}
