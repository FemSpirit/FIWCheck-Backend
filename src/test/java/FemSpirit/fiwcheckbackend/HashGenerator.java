package FemSpirit.fiwcheckbackend;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Scanner;

public class HashGenerator {
    public static void main(String[] args) {
        System.out.print("Passwort: ");
        String password = new Scanner(System.in).nextLine();
        System.out.println(new BCryptPasswordEncoder().encode(password));
    }
}