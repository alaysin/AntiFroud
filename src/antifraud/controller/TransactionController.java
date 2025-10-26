package antifraud.controller;

import antifraud.dto.RequestBodyDTO;
import antifraud.dto.ResponseBodyDTO;
import antifraud.entity.Transaction;
import antifraud.service.StolencardService;
import antifraud.service.SuspiciousIpService;
import antifraud.service.TransactionService;
import antifraud.service.TransactionValuesForCardService;
import antifraud.util.DateUtil;
import antifraud.util.StatusEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
public class TransactionController {
    private final List<String> allowedRegions = List.of("EAP", "ECA", "HIC", "LAC", "MENA", "SA", "SSA");
    ObjectMapper objectMapper = new ObjectMapper();
    private final SuspiciousIpService suspiciousIpService;
    private final StolencardService stolencardService;
    private final TransactionService transactionService;
    private final TransactionValuesForCardService transactionValuesForCardService;

    public TransactionController(SuspiciousIpService suspiciousIpService,
                                 StolencardService stolencardService,
                                 TransactionService transactionService,
                                 TransactionValuesForCardService transactionValuesForCardService
    ) {
        this.suspiciousIpService = suspiciousIpService;
        this.stolencardService = stolencardService;
        this.transactionService = transactionService;
        this.transactionValuesForCardService = transactionValuesForCardService;

    }

    @PostMapping("/api/antifraud/transaction")
    public ResponseEntity<ResponseBodyDTO> handlePostRequest(@RequestBody(required = false) RequestBodyDTO requestBody) throws ParseException {
        // Process the request body as needed

        if (isBadRequest(requestBody)
        ) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } else {

            Date currentDate = DateUtil.convertStringToDate(requestBody.getDate());
            Date oneHourAgo = new Date(currentDate.getTime() - 60 * 60 * 1000);
            var transaction = transactionService.save(requestBody, currentDate);
            var transactionValuesForCard = transactionValuesForCardService.saveIfNotExist(requestBody.getNumber());
            int transactionsFromRegionCount = transactionService.countDistinctRegionsExcluding(requestBody.getNumber(), oneHourAgo, currentDate, requestBody.getRegion());
            int transactionsFromIpCount = transactionService.countDistinctIpsExcluding(requestBody.getNumber(), oneHourAgo, currentDate, requestBody.getIp());
            System.out.println("TransactionsFromRegionCount: " + transactionsFromRegionCount);
            System.out.println("TransactionsFromIpCount: " + transactionsFromIpCount);
            System.out.println("Transaction Value: " + requestBody.getAmount());
            System.out.println("TransactionValuesForCard:" +
                    " Allowed: " +
                    transactionValuesForCard.getAllowedInt() +
                    " Manual: " +
                    transactionValuesForCard.getManualProcessingInt()

            );
            ResponseBodyDTO responseBodyDTO = new ResponseBodyDTO();
            String status = null;
            String info = null;
            if (requestBody.getAmount() <= transactionValuesForCard.getAllowedInt()) {
                status = StatusEnum.ALLOWED.name();
                info = "none";


            } else if (requestBody.getAmount() <= transactionValuesForCard.getManualProcessingInt()) {
                status = StatusEnum.MANUAL_PROCESSING.name();
                info = "amount";

            } else {
                status = StatusEnum.PROHIBITED.name();
                info = "amount";
            }
            if (stolencardService.existsCardNumber(requestBody.getNumber())) {
                if (Objects.equals(status, StatusEnum.MANUAL_PROCESSING.name()) ||
                        Objects.equals(status, StatusEnum.ALLOWED.name())) {
                    info = "card-number";
                    status = StatusEnum.PROHIBITED.name();
                } else {
                    status = StatusEnum.PROHIBITED.name();
                    info = info == null ? "card-number" : info + ", card-number";
                }
            }
            if (suspiciousIpService.existsIp(requestBody.getIp())) {
                if (Objects.equals(status, StatusEnum.MANUAL_PROCESSING.name())) {
                    info = "ip";
                    status = StatusEnum.PROHIBITED.name();
                } else if (Objects.equals(status, StatusEnum.ALLOWED.name())) {
                    info = "ip";
                    status = StatusEnum.MANUAL_PROCESSING.name();
                } else {
                    status = StatusEnum.PROHIBITED.name();
                    info = info == null ? "ip" : info + ", ip";
                }
            } if (transactionsFromIpCount == 2) {
                    status = StatusEnum.MANUAL_PROCESSING.name();
                    if ("none".equals(info)) {
                        info = null;
                    }
                    info = info == null ? "ip-correlation" : info + ", ip-correlation";

            }
            if (transactionsFromIpCount > 2) {
                    status = StatusEnum.PROHIBITED.name();
                if ("none".equals(info)) {
                    info = null;
                }
                    info = info == null ? "ip-correlation" : info + ", ip-correlation";

            }if (transactionsFromRegionCount == 2) {
                    status = StatusEnum.MANUAL_PROCESSING.name();
                if ("none".equals(info)) {
                    info = null;
                }
                    info = info == null ? "region-correlation" : info + ", region-correlation";

            }
            if (transactionsFromRegionCount > 2) {
                status = StatusEnum.PROHIBITED.name();
                if ("none".equals(info)) {
                    info = null;
                }
                info = info == null ? "region-correlation" : info + ", region-correlation";
            }
            transaction.setResult(status);
            transaction.setFeedback("");
            transactionService.updateTransaction(transaction);
            responseBodyDTO.setResult(status);
            responseBodyDTO.setInfo(info);
            return new ResponseEntity<>(responseBodyDTO, HttpStatus.OK);
        }
    }

    @PutMapping("/api/antifraud/transaction")
    public ResponseEntity<?> putTransactionFeedback(@RequestBody FeedBackResponse request) {
        var transactionId = request.transactionId;
        var feedback = request.feedback;
            if (!feedback.equals(StatusEnum.MANUAL_PROCESSING.name()) &&
                    !feedback.equals(StatusEnum.PROHIBITED.name()) &&
                    !feedback.equals(StatusEnum.ALLOWED.name())) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }


        Transaction transaction = transactionService.getTransactionById(Long.valueOf(transactionId));
        if (transaction == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (transaction.getFeedback() != null && !transaction.getFeedback().isEmpty()) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        if (transaction.getResult().equals(feedback)) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        transaction.setFeedback(feedback);
        transactionService.updateTransaction(transaction);
        transactionValuesForCardService.updateLimitCalculation(
                transaction.getNumber(),
                transaction.getAmount().intValue(),
                transaction.getResult(),
                feedback
        );
        return  new ResponseEntity<>(transaction, HttpStatus.OK);
    }

    @GetMapping("/api/antifraud/history")
    public ResponseEntity<List<Transaction>> getAllTransactionHistory() {
        return new ResponseEntity<>(transactionService.getAllTransactions(), HttpStatus.OK);
    }

    @GetMapping("/api/antifraud/history/{cardNumber}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(@PathVariable String cardNumber) {
        if (null == cardNumber || cardNumber.isEmpty() || !stolencardService.isCardNumberCorrect(cardNumber)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        List<Transaction> transactions = transactionService.getTransactionsByCardNumber(cardNumber);
        if (transactions.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(transactions);
    }


    private boolean isBadRequest(RequestBodyDTO requestBody) throws ParseException {
        return null == requestBody ||
                requestBody.getNumber() == null ||
                requestBody.getIp() == null ||
                requestBody.getAmount() == null ||
                requestBody.getRegion() == null ||
                requestBody.getDate() == null ||
                !stolencardService.isCardNumberCorrect(requestBody.getNumber()) ||
                !suspiciousIpService.isIpCorrect(requestBody.getIp()) ||
                null == requestBody.getAmount() || requestBody.getAmount() <= 0 ||
                !allowedRegions.contains(requestBody.getRegion()) ||
                !DateUtil.isDateValid(requestBody.getDate());
    }

    @PostMapping("api/antifraud/suspicious-ip")
    public ResponseEntity<?> postSuspiciousIp(@RequestBody SuspiciousIpPostRequest request) {
        var ip = request.ip;

        // Process the request body as needed
        if (null == ip || ip.isEmpty() || !suspiciousIpService.isIpCorrect(ip)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        if (suspiciousIpService.existsIp(ip)) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        var entity = suspiciousIpService.save(ip);
        return new ResponseEntity<>(entity, HttpStatus.OK);
    }

    @GetMapping("api/antifraud/suspicious-ip")
    public ResponseEntity<?> getSuspiciousIps(){
        return new ResponseEntity<>(suspiciousIpService.findAll(), HttpStatus.OK);
    }

    @DeleteMapping("api/antifraud/suspicious-ip/{ip}")
    @Transactional
    public ResponseEntity<?> deleteSuspiciousIp(@PathVariable String ip) {

        if (null == ip || ip.isEmpty() || !suspiciousIpService.isIpCorrect(ip)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        if (!suspiciousIpService.existsIp(ip)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        suspiciousIpService.deleteByIp(ip);
        return ResponseEntity.ok(new DeleteStatusResponse("IP " + ip + " successfully removed!"));

    }

    @PostMapping("api/antifraud/stolencard")
    public ResponseEntity<?> postStolencard(@RequestBody StolencardResponse request) {
        var number = request.number;

        // Process the request body as needed
        if (null == number || number.isEmpty() || !stolencardService.isCardNumberCorrect(number)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        if (stolencardService.existsCardNumber(number)) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        var entity = stolencardService.saveCardNumber(number);
        return new ResponseEntity<>(entity, HttpStatus.OK);
    }

    @GetMapping("api/antifraud/stolencard")
    public ResponseEntity<?> getStolencards(){
        return new ResponseEntity<>(stolencardService.findAll(), HttpStatus.OK);
    }

    @DeleteMapping("api/antifraud/stolencard/{cardNumber}")
    @Transactional
    public ResponseEntity<?> deleteStolencard(@PathVariable String cardNumber) {

        if (null == cardNumber || cardNumber.isEmpty() || !stolencardService.isCardNumberCorrect(cardNumber)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        if (!stolencardService.existsCardNumber(cardNumber)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        stolencardService.deleteByCardNumber(cardNumber);
        return ResponseEntity.ok(new DeleteStatusResponse("Card " + cardNumber + " successfully removed!"));
    }

    record SuspiciousIpPostRequest(String ip) { }
    record StolencardResponse(String number) { }
    record DeleteStatusResponse(String status) { }
    record FeedBackResponse(String transactionId, String feedback) { }
}
