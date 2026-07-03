package booking_system.config;

import booking_system.entity.Role;
import booking_system.entity.User;
import booking_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(
                    User.builder()
                            .username("admin")
                            .password(passwordEncoder.encode("admin123"))
                            .role(Role.ROLE_ADMIN)
                            .build()
            );
        }

        if (userRepository.findByUsername("user").isEmpty()) {
            userRepository.save(
                    User.builder()
                            .username("user")
                            .password(passwordEncoder.encode("user123"))
                            .role(Role.ROLE_USER)
                            .build()
            );
        }
    }
}