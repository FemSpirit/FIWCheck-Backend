package FemSpirit.fiwcheckbackend.user.service;
import FemSpirit.fiwcheckbackend.user.entity.Lecturer;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class UserEinladungsService {

    private final UserRepository userRepository;
    private final String aktivierungsUrl;
    private final SecureRandom secureRandom = new SecureRandom();

    public UserEinladungsService(
            UserRepository userRepository,
            @Value("${fiwcheck.invitation.url}") String aktivierungsUrl) {

        this.userRepository = userRepository;
        this.aktivierungsUrl = aktivierungsUrl;
    }

    /**
     * Erstellt einen zeitlich begrenzten Einladungslink
     * für einen inaktiven Lehrenden-Account
     */
    public String erstelleEinladungslink(Lecturer lecturer) {

        if (lecturer.isActive()) {
            throw new IllegalArgumentException(
                    "Der Account ist bereits aktiv."
            );
        }

        // Zufälligen Token generieren
        byte[] zufallsBytes = new byte[32];
        secureRandom.nextBytes(zufallsBytes);

        String token = HexFormat.of().formatHex(zufallsBytes);

        // Token/Ablaufdatum speichern
        lecturer.setEinladungsTokenHash(hashToken(token));
        lecturer.setEinladungsTokenAblauf(Instant.now().plus(Duration.ofHours(24)));

        userRepository.save(lecturer);

        // Einladungslink für den EMail Versand zurückgeben
        return aktivierungsUrl + "?token=" + token;
    }

    /**
     * Erstellt einen SHA-256-Hash des Einladungstokens
     */
    public String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Der Token konnte nicht gehasht werden.", e
            );
        }
    }
}
