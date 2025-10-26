package antifraud.repository;

import antifraud.entity.TransactionValuesForCard;
import org.springframework.data.repository.CrudRepository;

public interface TransactionsValueRepository extends CrudRepository<TransactionValuesForCard, String> {
    TransactionValuesForCard findByCardName(String cardName);
}
