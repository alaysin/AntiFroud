package antifraud.controller;

import antifraud.entity.AppUser;
import antifraud.repository.AppUserRepository;
import antifraud.util.StatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@RestController
public class AppUserController {
    public static final String ADMINISTRATOR = "ADMINISTRATOR";
    public static final String SUPPORT = "SUPPORT";
    public static final String MERCHANT = "MERCHANT";
    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final Logger logger = LoggerFactory.getLogger(AppUserController.class);
    public AppUserController(AppUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }
    @PostMapping("/api/auth/user")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        try {
            if (request.name == null || request.password == null || request.username == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            if (repository.findAppUserByUsername(request.username().toLowerCase()).isPresent()) {
                return ResponseEntity.status(409).body("Username is already taken!");
            }
            long quantity = repository.count();
                var user = new AppUser();
            user.setName(request.name);
            user.setUsername(request.username().toLowerCase());
            user.setPassword(passwordEncoder.encode(request.password()));

            if (quantity == 0) {
                user.setAuthority(ADMINISTRATOR);
                user.setLocked(false);
            } else {
                user.setAuthority(MERCHANT);
                user.setLocked(true);
            }
//            logger.info("User {} has been created", user.getName());

            repository.save(user);
            var userdata = repository.findAppUserByUsername(request.username().toLowerCase());

            return new ResponseEntity<>(new RegistrationResponse (
                    userdata.get().getId(),
                    userdata.get().getName(),
                    userdata.get().getUsername(),
                    userdata.get().getAuthority()), HttpStatus.CREATED
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/api/auth/list")
    public ResponseEntity<List<RegistrationResponse>> getAll() {
                List<AppUser> usersList = (List<AppUser>) repository.findAll();
                List<RegistrationResponse> responseList = new ArrayList<>();
                for (AppUser user : usersList) {
                    responseList.add(new RegistrationResponse(user.getId(), user.getName(), user.getUsername(), user.getAuthority()));
                }
        return ResponseEntity.ok(responseList);
    }

    @DeleteMapping("/api/auth/user/{username}")
    @Transactional
    public ResponseEntity<?> deleteUser(@PathVariable String username) {
        if (repository.existsByUsername(username.toLowerCase())){
            repository.deleteByUsername(username.toLowerCase());
            return new ResponseEntity<DeleteResponse> (new DeleteResponse(username, StatusEnum.DELETED.getValue()), HttpStatus.OK);
        }else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/api/auth/role")
    public ResponseEntity<?> updateRole(@RequestBody UpdateRole request) {
        var userOpt = repository.findAppUserByUsername(request.username().toLowerCase());
        if (userOpt.isPresent()) {
            var user = userOpt.get();
            var newRole = request.role().toUpperCase(Locale.ROOT);
            if (!newRole.equals(SUPPORT) && !newRole.equals(MERCHANT)) {
                return ResponseEntity.badRequest().body("Invalid role. Allowed roles are: ADMINISTRATOR, SUPPORT, MERCHANT.");
            }
            if (user.getAuthority().equals(newRole)) {
                return ResponseEntity.status(409).build();
            }
            user.setAuthority(newRole);
            repository.save(user);
            return ResponseEntity.ok(new RegistrationResponse(user.getId(), user.getName(), user.getUsername(), user.getAuthority()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
    }

    @PutMapping("/api/auth/access")
    public ResponseEntity<?> updateAccess(@RequestBody UpdateAccess request) {
        var userOpt = repository.findAppUserByUsername(request.username.toLowerCase());
        if (userOpt.isPresent()) {

            if (userOpt.get().getAuthority().equals(ADMINISTRATOR)) {
                return ResponseEntity.status(400).body("You cannot lock or unlock the ADMINISTRATOR account.");
            }else {
                if (request.operation().equals("UNLOCK")) {
                    userOpt.get().setLocked(false);
                } else {
                    userOpt.get().setLocked(true);
                }
                repository.save(userOpt.get());
                return ResponseEntity.ok().body(new UpdateAccessResponse("User " + request.username() + " " + request.operation().toLowerCase() + "ed!"));
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    record RegistrationRequest(String name, String username, String password) { }

    record RegistrationResponse(Long id, String name, String username, String role) { }

    record DeleteResponse(String username, String status) { }

    record UpdateRole(String username, String role) { }

    record UpdateAccess (String username, String operation) { }

    record UpdateAccessResponse (String status) { }
}
