package antifraud.entity;

import jakarta.persistence.*;

@Entity
public class TransactionValuesForCard {
    @Id
    private String cardName;
    private int allowedInt;
    private int manualProcessingInt;

    public TransactionValuesForCard(String cardName, int allowedInt, int manualProcessingInt) {
        this.cardName = cardName;
        this.allowedInt = allowedInt;
        this.manualProcessingInt = manualProcessingInt;
    }
    public TransactionValuesForCard() {
    }

    public int getManualProcessingInt() {
        return manualProcessingInt;
    }

    public void setManualProcessingInt(int manualProcessingInt) {
        this.manualProcessingInt = manualProcessingInt;
    }

    public int getAllowedInt() {
        return allowedInt;
    }

    public void setAllowedInt(int allowedInt) {
        this.allowedInt = allowedInt;
    }
}
