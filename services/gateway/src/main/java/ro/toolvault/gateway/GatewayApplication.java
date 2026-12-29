package ro.toolvault.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import ro.toolvault.shared.SharedConfiguration;

@SpringBootApplication
@ConfigurationPropertiesScan
@Import(SharedConfiguration.class)
public class GatewayApplication {

  public static void main(String[] args) {
    if (args.length == 1 && SetupCommands.run(args[0])) {
      return;
    }
    SpringApplication.run(GatewayApplication.class, args);
  }
}
