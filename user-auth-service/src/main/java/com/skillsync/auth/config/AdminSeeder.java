//package com.skillsync.auth.config;
//
//import com.skillsync.auth.entity.Role;
//import com.skillsync.auth.entity.User;
//import com.skillsync.auth.repository.UserRepository;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
///**
// * Seeds a single ROLE_ADMIN user on startup, only if one does not
// * already exist. This is the only way an admin account is ever created -
// * POST /auth/register always creates ROLE_LEARNER.
// */
//@Component
//public class AdminSeeder implements CommandLineRunner {
//
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    @Value("${app.admin.email}")
//    private String adminEmail;
//
//    @Value("${app.admin.password}")
//    private String adminPassword;
//
//    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
//        this.userRepository = userRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    @Override
//    public void run(String... args) {
//        if (userRepository.existsByRole(Role.ROLE_ADMIN)) {
//            return;
//        }
//
//        User admin = User.builder()
//                .name("SkillSync Admin")
//                .email(adminEmail)
//                .password(passwordEncoder.encode(adminPassword))
//                .role(Role.ROLE_ADMIN)
//                .enabled(true)
//                .bio("Default system administrator")
//                .build();
//
//        userRepository.save(admin);
//    }
//}
