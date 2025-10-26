package antifraud.service;


import antifraud.dto.RequestBodyDTO;
import antifraud.entity.Transaction;
import antifraud.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }


//    public boolean isDateValid(String date) {
//

    /// /        return transactionRepository.isDateValid(date);
//    }
    public boolean isTransactionIdExist(Long id) {
        return transactionRepository.existsById(id);
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id).orElse(null);
    }

    public List<Transaction> getAllTransactions() {
        return (List<Transaction>) transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByCardNumber(String cardNumber) {
        return transactionRepository.findAllByNumber(cardNumber);
    }

    public int countTransactionsByCardNumberRegionAndDateBetween(String cardNumber, String region, Date startDate, Date endDate) {

        return transactionRepository.countByNumberAndRegionAndDateBetween(cardNumber, region, startDate, endDate);
    }

    public int countTransactionsByCardNumberIpAndDateBetween(String cardNumber, String ip, Date startDate, Date endDate) {
        return transactionRepository.countByNumberAndIpAndDateBetween(cardNumber, ip, startDate, endDate);
    }

    public int countTransactionsByCardNumberAndDateBetween(String cardNumber, Date startDate, Date endDate) {
        return transactionRepository.countAllByNumberAndDateBetween(cardNumber, startDate, endDate);
    }

    public int countAllTransactionsByCardNumber(String cardNumber) {
        return transactionRepository.countAllByNumber(cardNumber);
    }

    public void saveTransaction(RequestBodyDTO requestBodyDTO, Date transactionDate) {
        Transaction transaction = new Transaction(requestBodyDTO.getAmount(), requestBodyDTO.getIp(),
                requestBodyDTO.getNumber(), requestBodyDTO.getRegion(), transactionDate);
        transactionRepository.save(transaction);
    }

    public Transaction save(RequestBodyDTO requestBodyDTO, Date transactionDate) {
        Transaction transaction = new Transaction(requestBodyDTO.getAmount(), requestBodyDTO.getIp(),
                requestBodyDTO.getNumber(), requestBodyDTO.getRegion(), transactionDate);
        return transactionRepository.save(transaction);
    }
    public Transaction updateTransaction(Transaction transaction) {
        return  transactionRepository.save(transaction);
    }

    public void deleteTransactionById(Long id) {
        transactionRepository.deleteById(id);
    }

    public List<String> getAllRegionsByCardNumberBetweenDates(String cardNumber, Date startDate, Date endDate) {
        return transactionRepository.findAllDistinctRegionsByNumberAndDateBetween(cardNumber, startDate, endDate);
    }

    public List<String> getAllIpsByCardNumberBetweenDates(String cardNumber, Date startDate, Date endDate) {
        return transactionRepository.findAllDistinctIpsByNumberAndDateBetween(cardNumber, startDate, endDate);
    }

    public int countAllDistinctRegionsByCardNumberBetweenDates(String cardNumber, Date startDate, Date endDate) {
        return transactionRepository.countAllDistinctRegionsByNumberAndDateBetween(cardNumber, startDate, endDate);
    }

    public int countAllDistinctIpsByCardNumberBetweenDates(String cardNumber, Date startDate, Date endDate) {
        return transactionRepository.countAllDistinctIpsByNumberAndDateBetween(cardNumber, startDate, endDate);
    }

    public int countDistinctRegionsExcluding(String cardNumber, Date from, Date to, String excludeRegion) {
        return transactionRepository.countDistinctRegionsExcluding(cardNumber, from, to, excludeRegion);
    }

    public int countDistinctIpsExcluding(String cardNumber, Date from, Date to, String excludeIp){
        return transactionRepository.countDistinctIpsExcluding(cardNumber, from, to, excludeIp);
    }
}
