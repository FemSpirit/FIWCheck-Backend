package FemSpirit.fiwcheckbackend.user.seeder;

import FemSpirit.fiwcheckbackend.role.entity.Role;
import FemSpirit.fiwcheckbackend.role.repository.RoleRepository;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@Profile("!test")
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Value("${admin.email:}")
    private String adminEmail;

    @Value("${admin.password-hash:}")
    private String adminPasswordHash;

    public AdminSeeder(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByName("admin").orElse(null);
        if (adminRole == null) {
            log.warn("Kein Admin angelegt: Rolle admin existiert nicht.");
            return;
        }

        if (userRepository.existsByRole(adminRole)) {
            return;
        }
        if (adminPasswordHash == null || !adminPasswordHash.startsWith("$2")) {
            log.warn("Kein Admin angelegt: admin.password-hash fehlt oder ist kein BCrypt-Hash.");
            return;
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail(adminEmail);
        admin.setPassword(adminPasswordHash);
        admin.setRole(adminRole);
        admin.setEnabled(true);
        userRepository.save(admin);

        log.info("Admin-Account wurde angelegt.");
    }
}