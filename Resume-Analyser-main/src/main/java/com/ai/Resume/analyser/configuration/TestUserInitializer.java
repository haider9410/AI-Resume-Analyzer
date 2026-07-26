package com.ai.Resume.analyser.configuration;

import com.ai.Resume.analyser.model.usersTable;
import com.ai.Resume.analyser.repository.usersTableRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class TestUserInitializer implements CommandLineRunner {

    @Autowired
    private usersTableRepo usersRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @Override
    public void run(String... args) throws Exception {
        String email = "demo@college.edu";
        if (!usersRepository.existsById(email)) {
            usersTable user = usersTable.builder()
                    .email(email)
                    .username("Demo User")
                    .password(passwordEncoder.encode("password123"))
                    .previousResults(false)
                    .build();
            usersRepository.save(user);
            System.out.println("==================================================");
            System.out.println(">>> DEMO USER CREATED OR UPDATED:");
            System.out.println(">>> Email: " + email);
            System.out.println(">>> Password: password123");
            System.out.println("==================================================");
        } else {
            // Update the password just to be 100% sure it's correct
            usersTable user = usersRepository.findById(email).orElseThrow();
            user.setPassword(passwordEncoder.encode("password123"));
            usersRepository.save(user);
            System.out.println("==================================================");
            System.out.println(">>> DEMO USER UPDATED WITH CORRECT PASSWORD");
            System.out.println("==================================================");
        }
    }
}
