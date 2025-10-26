package antifraud.repository;

import antifraud.entity.Stolencard;
import org.springframework.data.repository.CrudRepository;

public interface StolencardRepository extends CrudRepository<Stolencard, Long> {
    boolean existsByNumber(String number);

    void deleteByNumber(String number);
}
