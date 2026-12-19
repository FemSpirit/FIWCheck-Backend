package FemSpirit.fiwcheckbackend.user.seeder;

import FemSpirit.fiwcheckbackend.role.entity.Role;
import FemSpirit.fiwcheckbackend.role.repository.RoleRepository;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class AdminSeederTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void run_CalledTwice_CreatesExactlyOneAdmin() {
        // 1. Rolle "admin" in der H2-Testdatenbank anlegen
        roleRepository.findByName("admin").orElseGet(() -> {
            Role role = new Role();
            role.setName("admin");
            return roleRepository.save(role);
        });

        // 2. Seeder erstellen & @Value-Felder setzen
        //    (nötig, weil AdminSeeder im "test"-Profil per @Profile("!test") deaktiviert ist)
        AdminSeeder adminSeeder = new AdminSeeder(userRepository, roleRepository);
        ReflectionTestUtils.setField(adminSeeder, "adminEmail", "admin@htw-berlin.de");
        ReflectionTestUtils.setField(adminSeeder, "adminPasswordHash", "$2a$10$K1DSvS.Tg8mItfvhBhujLO56A8uhWT1Ma7LpDdNxLqZ.aew3YNyWy");

        // 3. Seeder zweimal ausführen
        adminSeeder.run();
        adminSeeder.run();

        // 4. Prüfen, dass genau EIN Admin in der Datenbank existiert
        long adminCount = userRepository.findAll().stream()
                .filter(user -> user.getRole() != null && "admin".equals(user.getRole().getName()))
                .count();

        assertThat(adminCount).isEqualTo(1);
    }
}