package antifraud.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    public static final String ADMINISTRATOR = "ADMINISTRATOR";
    public static final String SUPPORT = "SUPPORT";
    public static final String MERCHANT = "MERCHANT";
    RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .httpBasic(Customizer.withDefaults())
                .csrf(CsrfConfigurer::disable)                           // For modifying requests via Postman
                .exceptionHandling(handing -> handing
                        .authenticationEntryPoint(restAuthenticationEntryPoint) // Handles auth error
                )
                .headers(headers -> headers.frameOptions().disable())           // for Postman, the H2 console
                .authorizeHttpRequests(requests -> requests                     // manage access
                                .requestMatchers(HttpMethod.POST, "/api/auth/user").permitAll()
                                .requestMatchers("/actuator/shutdown").permitAll()      // needs to run test
                                .requestMatchers(HttpMethod.GET,"/api/auth/list").hasAnyAuthority(ADMINISTRATOR, SUPPORT)
                                .requestMatchers(HttpMethod.DELETE,"/api/auth/user/*").hasAuthority(ADMINISTRATOR)
                                .requestMatchers(HttpMethod.POST,"/api/antifraud/transaction").hasAuthority(MERCHANT)
                                .requestMatchers(HttpMethod.PUT,"/api/antifraud/transaction").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.GET ,"/api/antifraud/history").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.GET ,"/api/antifraud/history/*").hasAuthority(SUPPORT)
//                                .requestMatchers(HttpMethod.POST,"/api/antifraud/transaction").permitAll()
//                                .requestMatchers(HttpMethod.GET ,"/api/antifraud/history").permitAll()
//                                .requestMatchers(HttpMethod.PUT,"/api/antifraud/transaction").permitAll()
                                .requestMatchers(HttpMethod.PUT,"/api/auth/access").hasAuthority(ADMINISTRATOR)
                                .requestMatchers(HttpMethod.PUT,"/api/auth/role").hasAuthority(ADMINISTRATOR)
                                .requestMatchers(HttpMethod.POST, "api/antifraud/suspicious-ip").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.DELETE,  "api/antifraud/suspicious-ip/*").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.GET, "api/antifraud/suspicious-ip").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.POST, "api/antifraud/stolencard").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.DELETE,  "api/antifraud/stolencard/*").hasAuthority(SUPPORT)
                                .requestMatchers(HttpMethod.GET, "api/antifraud/stolencard").hasAuthority(SUPPORT)
//                                .requestMatchers(HttpMethod.POST, "api/antifraud/suspicious-ip").permitAll()
//                                .requestMatchers(HttpMethod.DELETE,  "api/antifraud/suspicious-ip/*").permitAll()
//                                .requestMatchers(HttpMethod.GET, "api/antifraud/suspicious-ip").permitAll()
//                                .requestMatchers(HttpMethod.POST, "api/antifraud/stolencard").permitAll()
//                                .requestMatchers(HttpMethod.DELETE,  "api/antifraud/stolencard/*").permitAll()
//                                .requestMatchers(HttpMethod.GET, "api/antifraud/stolencard").permitAll()

                        // other matchers
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // no session
                )
                // other configurations
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
