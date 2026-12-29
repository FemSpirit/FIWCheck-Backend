package FemSpirit.fiwcheckbackend.user.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserEmailService {

    private final String absender;
    private final JavaMailSender mailSender;
    public UserEmailService(@Value("${fiwcheck.mail.from}") String absender,
                            JavaMailSender mailSender) {
        this.absender = absender;
        this.mailSender = mailSender;
    }
    /**
     * Versendet eine Einladungs-E-Mail an eine lehrende Person
     */
    public void sendeEinladung(String email, String vorname,
                               String einladungsLink) {

        SimpleMailMessage nachricht = new SimpleMailMessage();

        nachricht.setFrom(absender);
        nachricht.setTo(email);
        nachricht.setSubject("Einladung zu FIWCheck");

        nachricht.setText(
                "Hallo " + vorname + ",\n\n"
                        + "für dich wurde ein Account bei FIWCheck erstellt.\n\n"
                        + "Über folgenden Link kannst du deinen Account aktivieren:\n"
                        + einladungsLink + "\n\n"
                        + "Bitte beachte, dass dieser Link zeitlich begrenzt "
                        + "und nur einmal verwendbar ist.\n\n"
                        + "Viele Grüße\n"
                        + "Dein FIWCheck-Team"
        );

        try {
            mailSender.send(nachricht);
        } catch (MailException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Die Einladungs-E-Mail konnte nicht versendet werden."
            );
        }
    }
}

