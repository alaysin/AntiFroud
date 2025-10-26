package antifraud.dto;

public class ResponseBodyDTO {
    private String result;
    private String info;

    public ResponseBodyDTO() {
    }

    public ResponseBodyDTO(String result) {
        this.result = result;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }
}
