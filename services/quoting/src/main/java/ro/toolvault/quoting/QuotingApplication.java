package ro.toolvault.quoting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import ro.toolvault.shared.SharedConfiguration;
import ro.toolvault.shared.security.ServiceSecurityConfiguration;

@SpringBootApplication
@ConfigurationPropertiesScan
@Import({SharedConfiguration.class, ServiceSecurityConfiguration.class})
public class QuotingApplication {

  public static void main(String[] args) {
    SpringApplication.run(QuotingApplication.class, args);
  }
}
