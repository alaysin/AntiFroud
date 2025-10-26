package antifraud.service;

import antifraud.entity.SuspiciousIp;
import antifraud.repository.SuspiciousIpRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SuspiciousIpService {
    private final SuspiciousIpRepository suspiciousIpRepository;

    private final String ZEROTO255
            = "(\\d{1,2}|(0|1)\\"
            + "d{2}|2[0-4]\\d|25[0-5])";
    private final String IPREGEX = ZEROTO255 + "\\."
            + ZEROTO255 + "\\."
            + ZEROTO255 + "\\."
            + ZEROTO255;

    public SuspiciousIpService(SuspiciousIpRepository suspiciousIpRepository) {
        this.suspiciousIpRepository = suspiciousIpRepository;
    }

    public boolean isIpCorrect(String ip) {
        if (ip == null) {
            return false;
        }
        Pattern p = Pattern.compile(IPREGEX);
        Matcher m = p.matcher(ip);
        return m.matches();
    }

    public boolean existsId(Integer id) {
        return suspiciousIpRepository.existsById(id);
    }

    public boolean existsIp(String ip) {
        return suspiciousIpRepository.existsByIp(ip);
    }

    public SuspiciousIp save(String ip) {
        SuspiciousIp suspiciousIp = new SuspiciousIp();
        suspiciousIp.setIp(ip);
        return suspiciousIpRepository.save(suspiciousIp);
    }

    public List<SuspiciousIp> findAll() {
        return (List<SuspiciousIp>) suspiciousIpRepository.findAll();
    }

    public void deleteByIp(String ip) {
        suspiciousIpRepository.deleteByIp(ip);
    }
}
