package com.example.sroi;

import com.example.sroi.domain.UserAccount;
import com.example.sroi.domain.enums.Role;
import com.example.sroi.repo.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component
public class DataSeeder {
    @Bean
    CommandLineRunner seedUsers(UserAccountRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("owner").isEmpty()) {
                repo.save(new UserAccount("owner", encoder.encode("owner123"), Role.OWNER, null));
            }
            if (repo.findByUsername("assistant1").isEmpty()) {
                // assistant1 先不綁 project（等你建立 project 後你再手動改 DB 綁定）
                repo.save(new UserAccount("assistant1", encoder.encode("assist123"), Role.ASSISTANT, null));
            }
        };
    }
}
