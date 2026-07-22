package com.rentalmanagement.config;

import com.rentalmanagement.constant.RoleName;
import com.rentalmanagement.entity.Category;
import com.rentalmanagement.entity.Role;
import com.rentalmanagement.entity.User;
import com.rentalmanagement.repository.CategoryRepository;
import com.rentalmanagement.repository.RoleRepository;
import com.rentalmanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
                           CategoryRepository categoryRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Seed roles
        Arrays.stream(RoleName.values()).forEach(roleName -> {
            if (roleRepository.findByName(roleName).isEmpty()) {
                roleRepository.save(new Role(null, roleName));
            }
        });

        // Seed default admin
        if (!userRepository.existsByEmail("admin@rental.com")) {
            Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("Admin role not found"));
            User admin = User.builder()
                .fullName("System Admin")
                .email("admin@rental.com")
                .phone("9000000000")
                .password(passwordEncoder.encode("Admin@1234"))
                .active(true)
                .emailVerified(true)
                .roles(new HashSet<>(Set.of(adminRole)))
                .build();
            userRepository.save(admin);
            System.out.println("Default admin created: admin@rental.com / Admin@1234");
        }

        // Seed categories
        List<String[]> defaultCategories = List.of(
            new String[]{"Camera", "Camera rentals"},
            new String[]{"Laptop", "Laptop rentals"},
            new String[]{"Bike", "Bike rentals"},
            new String[]{"Car", "Car rentals"},
            new String[]{"Tools", "Construction tools"},
            new String[]{"Furniture", "Furniture rentals"},
            new String[]{"Electronics", "Electronic devices"}
        );
        defaultCategories.forEach(c -> {
            if (!categoryRepository.existsByName(c[0])) {
                categoryRepository.save(Category.builder()
                    .name(c[0]).description(c[1]).active(true).build());
            }
        });
    }
}
