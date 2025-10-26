package antifraud.dto;

import java.util.Date;

public class RequestBodyDTO {
    private Long amount;
    private String ip;
    private String number;
    private String region;
    private String date;

    public RequestBodyDTO() {
    }

    public RequestBodyDTO(Long amount) {
        this.amount = amount;
    }

    public RequestBodyDTO(Long amount, String ip, String number) {
        this.amount = amount;
        this.ip = ip;
        this.number = number;
    }

    public RequestBodyDTO(Long amount, String ip, String number, String region, String date) {
        this.amount = amount;
        this.ip = ip;
        this.number = number;
        this.region = region;
        this.date = date;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
