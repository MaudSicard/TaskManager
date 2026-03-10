package org.example.taskmanager.config;

import jakarta.transaction.Transactional;
import org.example.taskmanager.domain.model.Task;
import org.example.taskmanager.domain.model.User;
import org.example.taskmanager.repository.TaskRepository;
import org.example.taskmanager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

/**
 * DATA INITIALIZER
 * ----------------
 * This class runs automatically at application startup and inserts
 * initial data into the database if it is empty.
 *
 * It creates:
 * - a default user (username: maud, password: 1234)
 * - a few sample tasks (not linked to a user yet)
 *
 * This is extremely useful for:
 * - testing authentication
 * - testing task endpoints
 * - avoiding manual database setup during development
 */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    @Transactional
    public CommandLineRunner initData(
            UserRepository userRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            // Create default user only if DB is empty
            if (userRepository.count() == 0) {

                User user = new User(
                        "maud",
                        passwordEncoder.encode("1234"),
                        "USER"
                );

                userRepository.save(user);

                System.out.println("✔ Default user created: maud / 1234");
            }

            // Create sample tasks only if DB is empty
            if (taskRepository.count() == 0) {

                User user = userRepository.findByUsername("maud").orElseThrow();

                Task t1 = new Task.Builder()
                        .title("Buy groceries")
                        .description("Milk, eggs, bread, fruits")
                        .completed(false)
                        .deadline(LocalDate.now().plusDays(2))
                        .build();

                Task t2 = new Task.Builder()
                        .title("Finish Spring Boot project")
                        .description("Implement JWT security and test endpoints")
                        .completed(false)
                        .deadline(LocalDate.now().plusDays(7))
                        .build();

                Task t3 = new Task.Builder()
                        .title("Call the dentist")
                        .description("Schedule annual check-up")
                        .completed(true)
                        .deadline(LocalDate.now().minusDays(1))
                        .build();

                taskRepository.save(t1);
                taskRepository.save(t2);
                taskRepository.save(t3);

                System.out.println("✔ Sample tasks created for user 'maud'");
            }
        };
    }
}
