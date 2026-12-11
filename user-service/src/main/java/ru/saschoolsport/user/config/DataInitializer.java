package ru.saschoolsport.user.config;

import feign.FeignException;
import jakarta.persistence.EntityExistsException;
import ru.saschoolsport.user.dto.RegisterRequest;
import ru.saschoolsport.user.entity.Sex;
import ru.saschoolsport.user.repository.UserRepository;
import ru.saschoolsport.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final int CART_CREATE_RETRIES = 20;
    private static final long CART_CREATE_DELAY_MS = 3_000;

    private final UserRepository userRepository;
    private final UserService userService;

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Value("${app.admin.email:admin@saschoolsport.ru}")
    private String adminEmail;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmailAndDeletedAtIsNull(adminEmail).isPresent()) {
            return;
        }

        RegisterRequest dto = new RegisterRequest();
        dto.setEmail(adminEmail);
        dto.setPassword(adminPassword);
        dto.setConfirmPassword(adminPassword);
        dto.setFirstName("Admin");
        dto.setLastName("Admin");
        dto.setSex(Sex.male);

        createAdminWithCart(dto);
    }

    /**
     * Registration also creates the cart. Cart-service may still be registering in Eureka
     * when this process starts, so the first attempts are expected to fail.
     */
    private void createAdminWithCart(RegisterRequest dto) {
        for (int attempt = 1; attempt <= CART_CREATE_RETRIES; attempt++) {
            try {
                userService.createUser(dto);
                log.info("Default admin user created");
                return;
            } catch (EntityExistsException e) {
                log.info("Default admin user already exists");
                return;
            } catch (FeignException e) {
                log.warn("Attempt {}/{}: cart-service unavailable ({}), retrying in {}ms...",
                        attempt, CART_CREATE_RETRIES, e.status(), CART_CREATE_DELAY_MS);
            } catch (RuntimeException e) {
                log.warn("Attempt {}/{}: could not create admin cart ({}), retrying in {}ms...",
                        attempt, CART_CREATE_RETRIES, e.toString(), CART_CREATE_DELAY_MS);
            }

            if (attempt < CART_CREATE_RETRIES) {
                try {
                    Thread.sleep(CART_CREATE_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.warn("Admin user creation interrupted");
                    return;
                }
            }
        }
        log.warn("Could not create the default admin after {} attempts", CART_CREATE_RETRIES);
    }
}
