package antifraud.error;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.UNAUTHORIZED)
public class AppUserIsLockedException extends AuthenticationException{
    public AppUserIsLockedException(String message) {
        super(message);
    }
    
}
