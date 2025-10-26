package antifraud.repository;

import antifraud.entity.Transaction;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface TransactionRepository extends CrudRepository<Transaction, Long> {
    List<Transaction> findAllByNumber(String number);

    int countByNumberAndRegionAndDateBetween(String number, String region, Date dateAfter, Date dateBefore);

    int countByNumberAndIpAndDateBetween(String cardNumber, String ip, Date startDate, Date endDate);

    int countAllByNumberAndDateBetween(String number, Date startDate, Date endDate);

    int countAllByNumber(String number);

    List<String> findAllDistinctRegionsByNumberAndDateBetween(String cardNumber, Date startDate, Date endDate);

    List<String> findAllDistinctIpsByNumberAndDateBetween(String cardNumber, Date startDate, Date endDate);

    @Query("SELECT COUNT(DISTINCT t.region) FROM Transaction t WHERE t.number = :cardNumber AND t.date BETWEEN :startDate AND :endDate")
    int countAllDistinctRegionsByNumberAndDateBetween(@Param("cardNumber") String cardNumber, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT COUNT(DISTINCT t.ip) FROM Transaction t WHERE t.number = :cardNumber AND t.date BETWEEN :startDate AND :endDate")
    int countAllDistinctIpsByNumberAndDateBetween(@Param("cardNumber") String cardNumber, @Param("startDate")  Date startDate, @Param("endDate") Date endDate);


    @Query("SELECT COUNT(DISTINCT t.region) FROM Transaction t WHERE t.number = :cardNumber AND t.date BETWEEN :from AND :to AND t.region <> :excludeRegion")
    int countDistinctRegionsExcluding(@Param("cardNumber") String cardNumber,
                                      @Param("from") Date from,
                                      @Param("to") Date to,
                                      @Param("excludeRegion") String excludeRegion);

    @Query("SELECT COUNT(DISTINCT t.ip) FROM Transaction t WHERE t.number = :cardNumber AND t.date BETWEEN :from AND :to AND t.ip <> :excludeIp")
    int countDistinctIpsExcluding(@Param("cardNumber") String cardNumber,
                                  @Param("from") Date from,
                                  @Param("to") Date to,
                                  @Param("excludeIp") String excludeIp);
}
