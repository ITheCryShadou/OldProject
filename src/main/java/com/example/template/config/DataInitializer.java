package com.example.template.config;

import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Role;
import com.example.template.enums.RoleName;
import com.example.template.repository.CategoryRepository;
import com.example.template.repository.RoleRepository;
import com.example.template.repository.UserRepository;
import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:}")
    private String adminUsername;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseGet(() -> roleRepository.save(new Role(null, RoleName.USER)));
        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(null, RoleName.ADMIN)));

        createDefaultCategories();
        createAdminIfConfigured(userRole, adminRole);
    }

    private void createDefaultCategories() {
        List.of("General", "Classic", "New")
                .forEach(name -> {
                    if (!categoryRepository.existsByNameIgnoreCase(name)) {
                        categoryRepository.save(Category.builder()
                                .name(name)
                                .description("Default exam category")
                                .active(true)
                                .build());
                    }
                });
    }

    private void createAdminIfConfigured(Role userRole, Role adminRole) {
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            return;
        }
        if (!userRepository.existsByEmail(adminEmail)) {
            userRepository.save(AppUser.builder()
                    .username(adminUsername.isBlank() ? "admin" : adminUsername)
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .blocked(false)
                    .roles(new HashSet<>(List.of(userRole, adminRole)))
                    .build());
        }
    }
}
