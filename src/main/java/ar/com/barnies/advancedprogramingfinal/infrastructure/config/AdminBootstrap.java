package ar.com.barnies.advancedprogramingfinal.infrastructure.config;

import ar.com.barnies.advancedprogramingfinal.application.port.in.RegisterUserUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.out.UserRepository;
import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    @Bean
    public ApplicationRunner seedAdmin(UserRepository userRepository,
                                       RegisterUserUseCase registerUser,
                                       @Value("${admin.bootstrap.username}") String adminUsername,
                                       @Value("${admin.bootstrap.password}") String adminPassword) {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Skipping admin bootstrap: user store is not empty");
                return;
            }
            registerUser.register(adminUsername, adminPassword, Role.ADMIN);
            log.info("Bootstrapped ADMIN user '{}'", adminUsername);
        };
    }
}
