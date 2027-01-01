package ro.toolvault.quoting.external;

import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Where the services are that quoting asks for data. */
@Validated
@ConfigurationProperties("tool-vault.services")
record ServiceAddresses(
    @NotNull URI catalogue, @NotNull URI interventions, @NotNull URI inventory) {}
