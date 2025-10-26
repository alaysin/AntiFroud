package antifraud.service;

import antifraud.entity.Stolencard;
import antifraud.repository.StolencardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StolencardService {
    private final StolencardRepository stolencardRepository;

    public StolencardService(StolencardRepository stolencardRepository) {
        this.stolencardRepository = stolencardRepository;
    }

    public boolean isCardNumberCorrect(String number) {
        int sum = 0;
        boolean alternate = false;

        // Iterate from right to left
        for (int i = number.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(number.substring(i, i + 1));

            // Double every second digit
            if (alternate) {
                n *= 2;
                // If the result is greater than 9, subtract 9
                if (n > 9) {
                    n -= 9;
                }
            }

            sum += n;
            alternate = !alternate; // Flip the alternate flag
        }

        // The number is valid if the total sum is a multiple of 10
        return (sum % 10 == 0);
    }

    public boolean existsCardNumber(String number) {
        return stolencardRepository.existsByNumber(number);
    }

    public Stolencard saveCardNumber(String number) {
        Stolencard stolencard = new Stolencard();
        stolencard.setNumber(number);
        return stolencardRepository.save(stolencard);
    }

    public void deleteByCardNumber(String number) {
        stolencardRepository.deleteByNumber(number);
    }
    public List<Stolencard> findAll(){
        return (List<Stolencard>) stolencardRepository.findAll();
    }
}
