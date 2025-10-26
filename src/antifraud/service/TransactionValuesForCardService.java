package antifraud.service;

import antifraud.entity.TransactionValuesForCard;
import antifraud.repository.TransactionsValueRepository;
import org.springframework.stereotype.Service;

@Service
public class TransactionValuesForCardService {
    public static final String ALLOWED = "ALLOWED";
    public static final String MANUAL_PROCESSING = "MANUAL_PROCESSING";
    public static final String PROHIBITED = "PROHIBITED";
    TransactionsValueRepository transactionsValueRepository;

    public TransactionValuesForCardService(TransactionsValueRepository transactionsValueRepository) {
        this.transactionsValueRepository = transactionsValueRepository;
    }

    public TransactionValuesForCard findByCardName(String cardName) {
        return transactionsValueRepository.findByCardName(cardName);
    }
    public TransactionValuesForCard saveIfNotExist(String cardName) {
        var transactionValuesForCard = transactionsValueRepository.findByCardName(cardName);
        if (transactionValuesForCard == null) {
            transactionValuesForCard = new TransactionValuesForCard(cardName, 200, 1500);
            return transactionsValueRepository.save(transactionValuesForCard);
        }
        return transactionValuesForCard;
    }
    public TransactionValuesForCard save(String cardName) {
        TransactionValuesForCard transactionValuesForCard = new TransactionValuesForCard(cardName, 200, 1500);
        return transactionsValueRepository.save(transactionValuesForCard);

    }

    public void updateLimitForCard(String cardName, int newLimit, String limitType) {
        var transactionValuesForCard = transactionsValueRepository.findByCardName(cardName);
        switch (limitType) {
            case ALLOWED -> transactionValuesForCard.setAllowedInt(newLimit);
            case MANUAL_PROCESSING -> transactionValuesForCard.setManualProcessingInt(newLimit);

        }
        transactionsValueRepository.save(transactionValuesForCard);

    }



    public void updateLimitCalculation(String cardName, int amount, String typeOfTransaction, String feedbackType) {

        var transactionValuesForCard = transactionsValueRepository.findByCardName(cardName);
        int allowed = transactionValuesForCard.getAllowedInt();
        int manual = transactionValuesForCard.getManualProcessingInt();
        if (typeOfTransaction.equals(ALLOWED)) {
            switch (feedbackType) {
                case MANUAL_PROCESSING -> {
                    allowed = decraeseLimit(allowed, amount);
                }
                case PROHIBITED -> {
                    allowed = decraeseLimit(allowed, amount);
                    manual = decraeseLimit(manual, amount);
                }
            }
        } else if (typeOfTransaction.equals(MANUAL_PROCESSING)) {
            switch (feedbackType) {
                case ALLOWED -> {
                    allowed = increaseLimit(allowed, amount);
                } case PROHIBITED -> {
                    manual = decraeseLimit(manual, amount);
                }
            }
        } else {
            switch (feedbackType) {
                case ALLOWED -> {
                    allowed = increaseLimit(allowed, amount);
                    manual = increaseLimit(manual, amount);
                }
                case MANUAL_PROCESSING -> {
                    manual = increaseLimit(manual, amount);

                }

            }
        }
        System.out.println("Allowed limit after calculation: " + allowed);
        System.out.println("Manual limit after calculation: " + manual);
        transactionValuesForCard.setAllowedInt(allowed);
        transactionValuesForCard.setManualProcessingInt(manual);

        transactionsValueRepository.save(transactionValuesForCard);
    }

    private int decraeseLimit(int currentLimit, int amount) {
        return (int) Math.ceil(0.8 * currentLimit - 0.2 * amount);
    }

    private int increaseLimit(int currentLimit, int amount) {
        return (int) Math.ceil(0.8 * currentLimit + 0.2 * amount);
    }

}
