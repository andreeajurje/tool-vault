package ro.toolvault.interventions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import ro.toolvault.shared.SharedConfiguration;
import ro.toolvault.shared.security.ServiceSecurityConfiguration;

@SpringBootApplication
@Import({SharedConfiguration.class, ServiceSecurityConfiguration.class})
public class InterventionsApplication {

  public static void main(String[] args) {
    SpringApplication.run(InterventionsApplication.class, args);
  }
}
