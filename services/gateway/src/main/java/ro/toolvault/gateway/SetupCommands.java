package ro.toolvault.gateway;

import java.io.Console;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Scanner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Commands that print values for the .env file. They don't start the gateway. */
final class SetupCommands {

  private SetupCommands() {}

  /** Returns false if there is no such command. */
  static boolean run(String command) {
    switch (command) {
      case "hash-password" -> hashPassword();
      case "generate-secrets" -> generateSecrets();
      default -> {
        return false;
      }
    }
    return true;
  }

  private static void hashPassword() {
    String password = readPassword();
    if (password.isBlank()) {
      System.err.println("The password is empty.");
      System.exit(1);
    }
    // The quotes stop Docker Compose from treating the $ signs in the hash as variables
    System.out.println("USER_PASSWORD_HASH='" + new BCryptPasswordEncoder().encode(password) + "'");
  }

  private static String readPassword() {
    Console console = System.console();
    if (console != null) {
      char[] password = console.readPassword("Password: ");
      return password == null ? "" : new String(password);
    }
    Scanner input = new Scanner(System.in);
    return input.hasNextLine() ? input.nextLine() : "";
  }

  private static void generateSecrets() {
    SecureRandom random = new SecureRandom();
    List<String> names =
        List.of(
            "JWT_SECRET",
            "POSTGRES_PASSWORD",
            "INVENTORY_DB_PASSWORD",
            "CATALOGUE_DB_PASSWORD",
            "QUOTING_DB_PASSWORD",
            "INTERVENTIONS_DB_PASSWORD");
    for (String name : names) {
      byte[] value = new byte[32];
      random.nextBytes(value);
      System.out.println(name + "=" + HexFormat.of().formatHex(value));
    }
  }
}
