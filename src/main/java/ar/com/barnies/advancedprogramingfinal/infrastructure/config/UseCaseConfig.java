package ar.com.barnies.advancedprogramingfinal.infrastructure.config;

import ar.com.barnies.advancedprogramingfinal.application.port.out.AnimeRepository;
import ar.com.barnies.advancedprogramingfinal.application.port.out.PasswordHasher;
import ar.com.barnies.advancedprogramingfinal.application.port.out.TokenProvider;
import ar.com.barnies.advancedprogramingfinal.application.port.out.UserRepository;
import ar.com.barnies.advancedprogramingfinal.application.service.AnimeService;
import ar.com.barnies.advancedprogramingfinal.application.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UseCaseConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    public AnimeService animeService(AnimeRepository animeRepository, Clock clock) {
        return new AnimeService(animeRepository, clock);
    }

    @Bean
    public AuthService authService(UserRepository userRepository,
                                   PasswordHasher passwordHasher,
                                   TokenProvider tokenProvider) {
        return new AuthService(userRepository, passwordHasher, tokenProvider);
    }
}
