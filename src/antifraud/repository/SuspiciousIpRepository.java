package antifraud.repository;

import antifraud.entity.SuspiciousIp;
import org.springframework.data.repository.CrudRepository;


public interface SuspiciousIpRepository extends CrudRepository<SuspiciousIp, Integer> {
    boolean existsByIp(String ip);

    void deleteByIp(String ip);
}
