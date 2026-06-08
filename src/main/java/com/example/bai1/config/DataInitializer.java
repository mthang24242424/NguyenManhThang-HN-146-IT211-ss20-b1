package com.example.bai1.config;

import com.example.bai1.model.Employee;
import com.example.bai1.model.Role;
import com.example.bai1.repository.EmployeeRepository;
import com.example.bai1.repository.RoleRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(
            RoleRepository roleRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));
            Role employeeRole = roleRepository.findByName("ROLE_EMPLOYEE")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_EMPLOYEE").build()));

            employeeRepository.findByUsername("admin")
                    .orElseGet(() -> employeeRepository.save(Employee.builder()
                            .username("admin")
                            .password(passwordEncoder.encode("admin123"))
                            .active(true)
                            .roles(Set.of(adminRole, employeeRole))
                            .build()));
        };
    }
}
